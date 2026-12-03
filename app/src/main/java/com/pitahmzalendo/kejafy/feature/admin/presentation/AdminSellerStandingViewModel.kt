package com.pitahmzalendo.kejafy.feature.admin.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pitahmzalendo.kejafy.core.network.userMessage
import com.pitahmzalendo.kejafy.feature.admin.domain.AdminRepository
import com.pitahmzalendo.kejafy.feature.agent.domain.model.AccountStanding
import com.pitahmzalendo.kejafy.feature.agent.domain.model.Strike
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface StandingDialog {
    data object Issue : StandingDialog
    data class Lift(val strike: Strike) : StandingDialog
}

data class AdminSellerStandingUiState(
    val isLoading: Boolean = true,
    val error: String? = null,
    val standing: AccountStanding? = null,
    val dialog: StandingDialog? = null,
    val isSaving: Boolean = false,
    val dialogError: String? = null,
    val message: String? = null
)

/** Admin: one seller's strikes; issue a strike or lift one. */
class AdminSellerStandingViewModel(private val repository: AdminRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminSellerStandingUiState())
    val uiState: StateFlow<AdminSellerStandingUiState> = _uiState.asStateFlow()

    private var sellerId = 0L

    fun start(id: Long) {
        if (id != sellerId) _uiState.value = AdminSellerStandingUiState()
        sellerId = id
        load()
    }

    fun load() {
        _uiState.update { it.copy(isLoading = it.standing == null, error = null) }
        viewModelScope.launch {
            repository.getSellerStanding(sellerId)
                .onSuccess { s -> _uiState.update { it.copy(isLoading = false, standing = s) } }
                .onFailure { e -> _uiState.update { it.copy(isLoading = false, error = e.userMessage()) } }
        }
    }

    fun open(dialog: StandingDialog) = _uiState.update { it.copy(dialog = dialog, dialogError = null) }

    fun close() = _uiState.update { if (it.isSaving) it else it.copy(dialog = null, dialogError = null) }

    fun issue(notes: String) {
        if (notes.isBlank()) return _uiState.update { it.copy(dialogError = "Explain what happened; the seller sees this.") }
        save("Strike issued.") { repository.issueStrike(sellerId, notes.trim()) }
    }

    fun lift(strikeId: Long, reason: String) {
        if (reason.isBlank()) return _uiState.update { it.copy(dialogError = "Give a reason for the record.") }
        save("Strike lifted. Standing recalculated.") { repository.liftStrike(strikeId, reason.trim()) }
    }

    fun messageShown() = _uiState.update { it.copy(message = null) }

    private fun save(success: String, block: suspend () -> Result<AccountStanding>) {
        if (_uiState.value.isSaving) return
        _uiState.update { it.copy(isSaving = true, dialogError = null) }
        viewModelScope.launch {
            block()
                .onSuccess { s -> _uiState.update { it.copy(isSaving = false, dialog = null, standing = s, message = success) } }
                .onFailure { e -> _uiState.update { it.copy(isSaving = false, dialogError = e.userMessage("Couldn't save. Please try again.")) } }
        }
    }
}
