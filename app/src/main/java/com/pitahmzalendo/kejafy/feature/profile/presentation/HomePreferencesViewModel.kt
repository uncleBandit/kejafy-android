package com.pitahmzalendo.kejafy.feature.profile.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pitahmzalendo.kejafy.core.network.httpCode
import com.pitahmzalendo.kejafy.core.network.userMessage
import com.pitahmzalendo.kejafy.feature.profile.domain.AccountRepository
import com.pitahmzalendo.kejafy.feature.profile.domain.HomePreferences
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomePreferencesUiState(
    val isLoading: Boolean = true,
    val needsSignIn: Boolean = false,
    val error: String? = null,
    val draft: HomePreferences = HomePreferences(),
    /** Typed budget, kept as text so a half-typed number isn't lost. */
    val minPriceText: String = "",
    val maxPriceText: String = "",
    val isSaving: Boolean = false,
    val message: String? = null
) {
    val minPrice get() = minPriceText.toLongOrNull()?.takeIf { it > 0 }
    val maxPrice get() = maxPriceText.toLongOrNull()?.takeIf { it > 0 }
    val priceProblem: String?
        get() = if (minPrice != null && maxPrice != null && minPrice!! > maxPrice!!) "The minimum is above the maximum." else null
}

/** Edits the home preferences saved on the account. */
class HomePreferencesViewModel(private val repository: AccountRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(HomePreferencesUiState())
    val uiState: StateFlow<HomePreferencesUiState> = _uiState.asStateFlow()

    private val _saved = MutableSharedFlow<HomePreferences>()
    /** Emits what was saved, so Explore can switch to it. */
    val saved: SharedFlow<HomePreferences> = _saved

    fun load() {
        _uiState.update { it.copy(isLoading = true, error = null, needsSignIn = false) }
        viewModelScope.launch {
            repository.getHomePreferences()
                .onSuccess { prefs ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            draft = prefs,
                            minPriceText = prefs.minPrice?.toString().orEmpty(),
                            maxPriceText = prefs.maxPrice?.toString().orEmpty()
                        )
                    }
                }
                .onFailure { e ->
                    _uiState.update {
                        if (e.httpCode == 401) it.copy(isLoading = false, needsSignIn = true)
                        else it.copy(isLoading = false, error = e.userMessage())
                    }
                }
        }
    }

    fun edit(change: (HomePreferences) -> HomePreferences) = _uiState.update { it.copy(draft = change(it.draft)) }

    /** Picking a different intent clears the budget: rent and sale prices use different scales. */
    fun setIntent(intent: com.pitahmzalendo.kejafy.feature.profile.domain.HomeIntent?) = _uiState.update {
        if (it.draft.intent == intent) it
        else it.copy(draft = it.draft.copy(intent = intent), minPriceText = "", maxPriceText = "")
    }

    fun setBudget(min: String, max: String) = _uiState.update {
        it.copy(minPriceText = min.filter(Char::isDigit).take(12), maxPriceText = max.filter(Char::isDigit).take(12))
    }

    fun save() {
        val state = _uiState.value
        if (state.isSaving || state.priceProblem != null) return
        _uiState.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            repository.saveHomePreferences(state.draft.copy(minPrice = state.minPrice, maxPrice = state.maxPrice))
                .onSuccess { prefs ->
                    _uiState.update { it.copy(isSaving = false, draft = prefs, message = "Preferences saved. Explore now starts with them.") }
                    _saved.emit(prefs)
                }
                .onFailure { e -> _uiState.update { it.copy(isSaving = false, message = e.userMessage("Couldn't save your preferences.")) } }
        }
    }

    fun messageShown() = _uiState.update { it.copy(message = null) }
}
