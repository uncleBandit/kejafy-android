package com.pitahmzalendo.kejafy.feature.profile.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pitahmzalendo.kejafy.core.auth.UserRole
import com.pitahmzalendo.kejafy.core.network.httpCode
import com.pitahmzalendo.kejafy.core.network.userMessage
import com.pitahmzalendo.kejafy.feature.profile.domain.AccountRepository
import com.pitahmzalendo.kejafy.feature.profile.domain.Membership
import com.pitahmzalendo.kejafy.feature.profile.domain.PlanOption
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MembershipUiState(
    val isLoading: Boolean = true,
    val needsSignIn: Boolean = false,
    val error: String? = null,
    val membership: Membership? = null,
    /** Only approved sellers (AGENT role) can buy a plan; null until the profile loads. */
    val role: UserRole? = null,
    /** Plan code picked by the user; null shows the current plan, or the first one, as selected. */
    val selectedPlan: String? = null,
    val phone: String = "",
    val payment: PaymentPhase = PaymentPhase.Idle
) {
    val phoneValid get() = isMpesaPhone(phone)

    val isSeller get() = role == UserRole.AGENT

    val selectedOption: PlanOption?
        get() {
            val plans = membership?.plans.orEmpty()
            val code = selectedPlan ?: membership?.planCode?.takeIf { membership.active }
            return plans.firstOrNull { it.code == code } ?: plans.firstOrNull()
        }
}

class MembershipViewModel(private val repository: AccountRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(MembershipUiState())
    val uiState: StateFlow<MembershipUiState> = _uiState.asStateFlow()

    private var pollJob: Job? = null

    fun load() {
        if (_uiState.value.payment.isBusy) return
        _uiState.update { it.copy(isLoading = it.membership == null, error = null, needsSignIn = false) }
        viewModelScope.launch {
            val profile = repository.getProfile().getOrElse { e ->
                _uiState.update {
                    if (e.httpCode == 401) it.copy(isLoading = false, needsSignIn = true)
                    else it.copy(isLoading = false, error = e.userMessage())
                }
                return@launch
            }
            _uiState.update { state ->
                state.copy(role = profile.role, phone = state.phone.ifBlank { profile.phoneNumber.orEmpty() })
            }
            repository.getMembership()
                .onSuccess { membership -> _uiState.update { it.copy(isLoading = false, membership = membership) } }
                .onFailure { e ->
                    _uiState.update {
                        if (e.httpCode == 401) it.copy(isLoading = false, needsSignIn = true)
                        else it.copy(isLoading = false, error = e.userMessage())
                    }
                }
        }
    }

    fun selectPlan(code: String) = _uiState.update { it.copy(selectedPlan = code) }

    fun updatePhone(phone: String) = _uiState.update { it.copy(phone = cleanPhoneInput(phone)) }

    fun pay() {
        val state = _uiState.value
        val plan = state.selectedOption ?: return
        if (state.membership?.canBuyPlans != true || !state.isSeller || !state.phoneValid) return
        if (state.payment.isBusy) return
        _uiState.update { it.copy(payment = PaymentPhase.Sending) }
        viewModelScope.launch {
            repository.payWithMpesa(plan.code, state.phone)
                .onSuccess { transactionId ->
                    _uiState.update { it.copy(payment = PaymentPhase.WaitingForPin) }
                    pollJob?.cancel()
                    pollJob = launch {
                        val result = repository.awaitPayment(
                            transactionId,
                            "We didn't hear back from M-Pesa. If you paid, your plan will switch on shortly."
                        )
                        if (result is PaymentPhase.Succeeded) {
                            repository.getMembership().onSuccess { m -> _uiState.update { it.copy(membership = m) } }
                        }
                        _uiState.update { it.copy(payment = result) }
                    }
                }
                .onFailure { e -> _uiState.update { it.copy(payment = PaymentPhase.Failed(e.userMessage("Couldn't start the payment."))) } }
        }
    }

    fun payByCard() {
        val state = _uiState.value
        val plan = state.selectedOption ?: return
        if (state.membership?.canBuyPlans != true || !state.isSeller || state.payment.isBusy) return
        _uiState.update { it.copy(payment = PaymentPhase.Sending) }
        viewModelScope.launch {
            repository.startCardPayment(plan.code)
                .onSuccess { checkout -> _uiState.update { it.copy(payment = PaymentPhase.CardSheet(checkout)) } }
                .onFailure { e -> _uiState.update { it.copy(payment = PaymentPhase.Failed(e.userMessage("Couldn't start the card payment."))) } }
        }
    }

    fun cardSheetPresented() = _uiState.update { s ->
        (s.payment as? PaymentPhase.CardSheet)?.let { s.copy(payment = it.copy(presented = true)) } ?: s
    }

    fun onCardOutcome(outcome: CardSheetOutcome) {
        val transactionId = (_uiState.value.payment as? PaymentPhase.CardSheet)?.checkout?.transactionId ?: return
        when (outcome) {
            CardSheetOutcome.Canceled -> _uiState.update { it.copy(payment = PaymentPhase.Idle) }
            is CardSheetOutcome.Failed -> _uiState.update { it.copy(payment = PaymentPhase.Failed(outcome.message)) }
            CardSheetOutcome.Completed -> {
                _uiState.update { it.copy(payment = PaymentPhase.ConfirmingCard(transactionId)) }
                pollJob?.cancel()
                pollJob = viewModelScope.launch {
                    val result = repository.awaitPayment(
                        transactionId,
                        "Your card payment is still being confirmed. Your plan will switch on shortly."
                    )
                    if (result is PaymentPhase.Succeeded) {
                        repository.getMembership().onSuccess { m -> _uiState.update { it.copy(membership = m) } }
                    }
                    _uiState.update { it.copy(payment = result) }
                }
            }
        }
    }

    fun cancelWaiting() {
        pollJob?.cancel()
        _uiState.update { it.copy(payment = PaymentPhase.Idle) }
    }

    fun resetPayment() = _uiState.update { it.copy(payment = PaymentPhase.Idle) }

    /** Clears the pick after a purchase, so the screen shows the new current plan. */
    fun finish() = _uiState.update { it.copy(payment = PaymentPhase.Idle, selectedPlan = null) }
}
