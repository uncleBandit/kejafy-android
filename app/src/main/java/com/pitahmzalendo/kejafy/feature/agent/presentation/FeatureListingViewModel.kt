package com.pitahmzalendo.kejafy.feature.agent.presentation

import com.pitahmzalendo.kejafy.feature.profile.presentation.isBusy
import com.pitahmzalendo.kejafy.feature.profile.presentation.CardSheetOutcome
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pitahmzalendo.kejafy.core.network.userMessage
import com.pitahmzalendo.kejafy.feature.agent.domain.model.AgentListing
import com.pitahmzalendo.kejafy.feature.agent.domain.repository.AgentRepository
import com.pitahmzalendo.kejafy.feature.profile.domain.AccountRepository
import com.pitahmzalendo.kejafy.feature.profile.domain.FeaturedPackage
import com.pitahmzalendo.kejafy.feature.profile.presentation.PaymentPhase
import com.pitahmzalendo.kejafy.feature.profile.presentation.awaitPayment
import com.pitahmzalendo.kejafy.feature.profile.presentation.cleanPhoneInput
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FeatureListingUiState(
    val isLoading: Boolean = true,
    val error: String? = null,
    val listing: AgentListing? = null,
    val packages: List<FeaturedPackage> = emptyList(),
    /** Package code picked; null = the first one. */
    val selectedCode: String? = null,
    val phone: String = "",
    val payment: PaymentPhase = PaymentPhase.Idle
) {
    val selected get() = packages.firstOrNull { it.code == selectedCode } ?: packages.firstOrNull()
}

/** A seller pays to put one of their live listings at the top of the feed. */
class FeatureListingViewModel(
    private val accountRepository: AccountRepository,
    private val agentRepository: AgentRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(FeatureListingUiState())
    val uiState: StateFlow<FeatureListingUiState> = _uiState.asStateFlow()

    private var pollJob: Job? = null
    private var listingId: Long? = null

    fun load(id: Long) {
        if (_uiState.value.payment.isBusy && id == listingId) return
        if (id != listingId) {
            pollJob?.cancel()
            _uiState.update { FeatureListingUiState(phone = it.phone) }
        }
        listingId = id
        _uiState.update { it.copy(isLoading = it.listing == null, error = null) }
        viewModelScope.launch {
            val packages = async { accountRepository.getFeaturedPackages() }
            val listing = agentRepository.getListing(id).getOrElse { e ->
                _uiState.update { it.copy(isLoading = false, error = e.userMessage("Couldn't load the listing.")) }
                return@launch
            }
            val pkgs = packages.await().getOrElse { e ->
                _uiState.update { it.copy(isLoading = false, error = e.userMessage("Couldn't load the featured packages.")) }
                return@launch
            }
            _uiState.update { it.copy(isLoading = false, listing = listing, packages = pkgs) }
            if (_uiState.value.phone.isBlank()) {
                accountRepository.getProfile().onSuccess { p -> p.phoneNumber?.let { ph -> _uiState.update { it.copy(phone = ph) } } }
            }
        }
    }

    fun select(code: String) = _uiState.update { it.copy(selectedCode = code) }

    fun updatePhone(phone: String) = _uiState.update { it.copy(phone = cleanPhoneInput(phone)) }

    fun pay() {
        val state = _uiState.value
        val listing = state.listing ?: return
        val pkg = state.selected ?: return
        if (state.payment.isBusy) return
        _uiState.update { it.copy(payment = PaymentPhase.Sending) }
        viewModelScope.launch {
            accountRepository.payForFeature(listing.id, pkg.code, state.phone)
                .onSuccess { transactionId ->
                    _uiState.update { it.copy(payment = PaymentPhase.WaitingForPin) }
                    pollJob?.cancel()
                    pollJob = launch {
                        val result = accountRepository.awaitPayment(
                            transactionId,
                            "We didn't hear back from M-Pesa. If you paid, your listing will be featured shortly."
                        )
                        if (result is PaymentPhase.Succeeded) {
                            agentRepository.getListing(listing.id).onSuccess { l -> _uiState.update { it.copy(listing = l) } }
                        }
                        _uiState.update { it.copy(payment = result) }
                    }
                }
                .onFailure { e -> _uiState.update { it.copy(payment = PaymentPhase.Failed(e.userMessage("Couldn't start the payment."))) } }
        }
    }

    fun payByCard() {
        val state = _uiState.value
        val listing = state.listing ?: return
        val pkg = state.selected ?: return
        if (state.payment.isBusy) return
        _uiState.update { it.copy(payment = PaymentPhase.Sending) }
        viewModelScope.launch {
            accountRepository.startFeatureCardPayment(listing.id, pkg.code)
                .onSuccess { checkout -> _uiState.update { it.copy(payment = PaymentPhase.CardSheet(checkout)) } }
                .onFailure { e -> _uiState.update { it.copy(payment = PaymentPhase.Failed(e.userMessage("Couldn't start the card payment."))) } }
        }
    }

    fun cardSheetPresented() = _uiState.update { s ->
        (s.payment as? PaymentPhase.CardSheet)?.let { s.copy(payment = it.copy(presented = true)) } ?: s
    }

    fun onCardOutcome(outcome: CardSheetOutcome) {
        val transactionId = (_uiState.value.payment as? PaymentPhase.CardSheet)?.checkout?.transactionId ?: return
        val listingId = _uiState.value.listing?.id ?: return
        when (outcome) {
            CardSheetOutcome.Canceled -> _uiState.update { it.copy(payment = PaymentPhase.Idle) }
            is CardSheetOutcome.Failed -> _uiState.update { it.copy(payment = PaymentPhase.Failed(outcome.message)) }
            CardSheetOutcome.Completed -> {
                _uiState.update { it.copy(payment = PaymentPhase.ConfirmingCard(transactionId)) }
                pollJob?.cancel()
                pollJob = viewModelScope.launch {
                    val result = accountRepository.awaitPayment(
                        transactionId,
                        "Your card payment is still being confirmed. Your listing will be featured shortly."
                    )
                    if (result is PaymentPhase.Succeeded) {
                        agentRepository.getListing(listingId).onSuccess { l -> _uiState.update { it.copy(listing = l) } }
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
}
