package com.pitahmzalendo.kejafy.feature.auth.presentation

import com.pitahmzalendo.kejafy.feature.listings.domain.model.PropertyType
import com.pitahmzalendo.kejafy.feature.profile.domain.HomeIntent
import com.pitahmzalendo.kejafy.feature.profile.domain.HomePreferences
import com.pitahmzalendo.kejafy.feature.profile.domain.AccountRepository
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pitahmzalendo.kejafy.feature.auth.domain.usecase.CompleteOnboardingUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class OnboardingViewModel(
    private val completeOnboardingUseCase: CompleteOnboardingUseCase,
    private val accountRepository: AccountRepository,
    private val isSignedIn: () -> Boolean
) : ViewModel() {

    private val _uiState = MutableStateFlow(OnboardingUiState())
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

    fun selectIntent(intent: UserIntent) {
        _uiState.update {
            // Rent (monthly) and buy prices use different scales, so a range
            // picked for one makes no sense for the other.
            if (it.selectedIntent == intent) it
            else it.copy(selectedIntent = intent, minPrice = "", maxPrice = "")
        }
    }

    fun updatePreferredArea(area: String) {
        _uiState.update { it.copy(preferredArea = area) }
    }

    fun updatePropertyType(type: String) {
        _uiState.update { it.copy(propertyType = type) }
    }

    fun updatePriceRange(min: String, max: String) {
        _uiState.update { it.copy(minPrice = min, maxPrice = max) }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        _uiState.update { it.copy(notificationsEnabled = enabled) }
    }

    fun onNextClick() {
        val nextStep = when (_uiState.value.currentStep) {
            OnboardingStep.INTENT_SELECTION -> OnboardingStep.PREFERRED_AREA
            OnboardingStep.PREFERRED_AREA -> OnboardingStep.PROPERTY_TYPE
            OnboardingStep.PROPERTY_TYPE -> OnboardingStep.PRICE_RANGE
            OnboardingStep.PRICE_RANGE -> OnboardingStep.NOTIFICATIONS
            OnboardingStep.NOTIFICATIONS -> {
                completeOnboarding()
                return
            }
        }
        _uiState.update { it.copy(currentStep = nextStep) }
    }

    fun onBackClick() {
        val prevStep = when (_uiState.value.currentStep) {
            OnboardingStep.INTENT_SELECTION -> OnboardingStep.INTENT_SELECTION
            OnboardingStep.PREFERRED_AREA -> OnboardingStep.INTENT_SELECTION
            OnboardingStep.PROPERTY_TYPE -> OnboardingStep.PREFERRED_AREA
            OnboardingStep.PRICE_RANGE -> OnboardingStep.PROPERTY_TYPE
            OnboardingStep.NOTIFICATIONS -> OnboardingStep.PRICE_RANGE
        }
        _uiState.update { it.copy(currentStep = prevStep) }
    }

    fun completeOnboarding() {
        viewModelScope.launch {
            // Guests have no account to save to; they can set preferences from Profile after signing in.
            if (isSignedIn()) {
                accountRepository.saveHomePreferences(_uiState.value.toPreferences())
                    .onFailure { Log.w("OnboardingViewModel", "Couldn't save home preferences", it) }
            }
            completeOnboardingUseCase()
            _uiState.update { it.copy(isCompleted = true) }
        }
    }
}

/** Onboarding's answers as saved preferences. A slider at 0 or at its top end means "no limit". */
private fun OnboardingUiState.toPreferences(): HomePreferences {
    val forSale = selectedIntent == UserIntent.BUY || selectedIntent == UserIntent.INVEST
    val scaleMax = if (forSale) 200_000_000L else 500_000L
    return HomePreferences(
        intent = when (selectedIntent) {
            UserIntent.RENT -> HomeIntent.RENT
            UserIntent.BUY -> HomeIntent.BUY
            UserIntent.INVEST -> HomeIntent.INVEST
            null -> null
        },
        neighbourhood = preferredArea.trim().ifBlank { null },
        propertyTypes = PropertyType.entries.filter { it.name == propertyType }.toSet(),
        minPrice = minPrice.toLongOrNull()?.takeIf { it > 0 },
        maxPrice = maxPrice.toLongOrNull()?.takeIf { it in 1 until scaleMax },
        notificationsEnabled = notificationsEnabled
    )
}
