package com.pitahmzalendo.kejafy.feature.profile.presentation

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pitahmzalendo.kejafy.core.network.httpCode
import com.pitahmzalendo.kejafy.core.network.userMessage
import com.pitahmzalendo.kejafy.feature.profile.domain.AccountRepository
import com.pitahmzalendo.kejafy.feature.profile.domain.Membership
import com.pitahmzalendo.kejafy.feature.profile.domain.MembershipPlan
import com.pitahmzalendo.kejafy.feature.profile.domain.PaymentState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface PaymentPhase {
    data object Idle : PaymentPhase
    data object Sending : PaymentPhase
    /** The STK push reached the phone; waiting for the user's PIN. */
    data object WaitingForPin : PaymentPhase
    data class Succeeded(val receipt: String?) : PaymentPhase
    data class Failed(val reason: String) : PaymentPhase
}

data class MembershipUiState(
    val isLoading: Boolean = true,
    val needsSignIn: Boolean = false,
    val error: String? = null,
    val membership: Membership? = null,
    val selectedPlan: MembershipPlan = MembershipPlan.MONTHLY,
    val phone: String = "",
    val payment: PaymentPhase = PaymentPhase.Idle
) {
    val phoneValid get() = PHONE.matches(phone.replace(" ", ""))

    private companion object {
        // Same rule as the backend: a Safaricom number, 07…/01… or 2547…/2541…
        val PHONE = Regex("^(0[71][0-9]{8}|\\+?254[71][0-9]{8})$")
    }
}

class MembershipViewModel(private val repository: AccountRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(MembershipUiState())
    val uiState: StateFlow<MembershipUiState> = _uiState.asStateFlow()

    private var pollJob: Job? = null

    fun load() {
        if (_uiState.value.payment is PaymentPhase.WaitingForPin) return
        _uiState.update { it.copy(isLoading = it.membership == null, error = null, needsSignIn = false) }
        viewModelScope.launch {
            repository.getMembership()
                .onSuccess { membership -> _uiState.update { it.copy(isLoading = false, membership = membership) } }
                .onFailure { e ->
                    _uiState.update {
                        if (e.httpCode == 401) it.copy(isLoading = false, needsSignIn = true)
                        else it.copy(isLoading = false, error = e.userMessage())
                    }
                }
            if (_uiState.value.phone.isBlank()) {
                repository.getProfile().onSuccess { profile ->
                    profile.phoneNumber?.let { phone -> _uiState.update { it.copy(phone = phone) } }
                }
            }
        }
    }

    fun selectPlan(plan: MembershipPlan) = _uiState.update { it.copy(selectedPlan = plan) }

    fun updatePhone(phone: String) = _uiState.update { it.copy(phone = phone.filter { c -> c.isDigit() || c == '+' }.take(13)) }

    fun pay() {
        val state = _uiState.value
        if (!state.phoneValid || state.payment is PaymentPhase.Sending || state.payment is PaymentPhase.WaitingForPin) return
        _uiState.update { it.copy(payment = PaymentPhase.Sending) }
        viewModelScope.launch {
            repository.payWithMpesa(state.selectedPlan, state.phone)
                .onSuccess { transactionId ->
                    _uiState.update { it.copy(payment = PaymentPhase.WaitingForPin) }
                    poll(transactionId)
                }
                .onFailure { e -> _uiState.update { it.copy(payment = PaymentPhase.Failed(e.userMessage("Couldn't start the payment."))) } }
        }
    }

    /** Checks every 3 s for up to ~2 minutes; M-Pesa prompts time out after about a minute. */
    private fun poll(transactionId: Long) {
        pollJob?.cancel()
        pollJob = viewModelScope.launch {
            repeat(40) {
                delay(3_000)
                val update = repository.getPaymentStatus(transactionId).getOrElse { e ->
                    Log.w(TAG, "Status check failed", e)
                    return@repeat
                }
                when (update.state) {
                    PaymentState.PENDING -> Unit
                    PaymentState.SUCCEEDED -> {
                        _uiState.update { it.copy(payment = PaymentPhase.Succeeded(update.receipt)) }
                        repository.getMembership().onSuccess { m -> _uiState.update { it.copy(membership = m) } }
                        return@launch
                    }
                    PaymentState.FAILED, PaymentState.EXPIRED -> {
                        _uiState.update {
                            it.copy(payment = PaymentPhase.Failed(update.failureReason ?: "The payment didn't go through. You haven't been charged."))
                        }
                        return@launch
                    }
                }
            }
            _uiState.update {
                it.copy(payment = PaymentPhase.Failed("We didn't hear back from M-Pesa. If you paid, your membership will appear shortly."))
            }
        }
    }

    fun cancelWaiting() {
        pollJob?.cancel()
        _uiState.update { it.copy(payment = PaymentPhase.Idle) }
    }

    fun resetPayment() = _uiState.update { it.copy(payment = PaymentPhase.Idle) }

    private companion object {
        const val TAG = "MembershipViewModel"
    }
}
