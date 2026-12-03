package com.pitahmzalendo.kejafy.feature.profile.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pitahmzalendo.kejafy.core.network.userMessage
import com.pitahmzalendo.kejafy.feature.listings.domain.model.MyReport
import com.pitahmzalendo.kejafy.feature.listings.domain.repository.ListingRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MyReportsUiState(
    val isLoading: Boolean = true,
    val error: String? = null,
    val reports: List<MyReport> = emptyList()
)

/** Reports the signed-in user filed, and what happened to them. */
class MyReportsViewModel(private val listingRepository: ListingRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(MyReportsUiState())
    val uiState: StateFlow<MyReportsUiState> = _uiState.asStateFlow()

    fun load() {
        _uiState.update { it.copy(isLoading = it.reports.isEmpty(), error = null) }
        viewModelScope.launch {
            listingRepository.getMyReports()
                .onSuccess { reports -> _uiState.update { it.copy(isLoading = false, reports = reports) } }
                .onFailure { e -> _uiState.update { it.copy(isLoading = false, error = e.userMessage()) } }
        }
    }
}
