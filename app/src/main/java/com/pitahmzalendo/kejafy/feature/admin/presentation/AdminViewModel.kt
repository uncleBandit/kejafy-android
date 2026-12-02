package com.pitahmzalendo.kejafy.feature.admin.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pitahmzalendo.kejafy.core.network.httpCode
import com.pitahmzalendo.kejafy.core.network.userMessage
import com.pitahmzalendo.kejafy.feature.admin.domain.AdminQueues
import com.pitahmzalendo.kejafy.feature.admin.domain.AdminRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AdminTab(val label: String) { Agents("Agents"), Listings("Listings"), Reports("Reports") }

data class AdminUiState(
    val isLoading: Boolean = true,
    val error: String? = null,
    /** The signed-in account isn't an admin (or the session expired). */
    val notAllowed: Boolean = false,
    val queues: AdminQueues = AdminQueues(emptyList(), emptyList(), emptyList(), emptyList()),
    val tab: AdminTab = AdminTab.Agents,
    /** Items with an approve/reject in flight. */
    val busy: Set<Long> = emptySet(),
    val message: String? = null
)

class AdminViewModel(private val repository: AdminRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminUiState())
    val uiState: StateFlow<AdminUiState> = _uiState.asStateFlow()

    fun load() {
        _uiState.update { it.copy(isLoading = true, error = null, notAllowed = false) }
        viewModelScope.launch {
            repository.loadQueues()
                .onSuccess { queues -> _uiState.update { it.copy(isLoading = false, queues = queues) } }
                .onFailure { e ->
                    val notAllowed = e.httpCode == 401 || e.httpCode == 403
                    _uiState.update { it.copy(isLoading = false, notAllowed = notAllowed, error = if (notAllowed) null else e.userMessage()) }
                }
        }
    }

    fun selectTab(tab: AdminTab) = _uiState.update { it.copy(tab = tab) }

    fun approveApplication(id: Long) = act(id, "Agent approved. They'll get agent tools after signing in again.") {
        repository.approveApplication(id).onSuccess { removeApplication(id) }
    }

    fun rejectApplication(id: Long, reason: String) = act(id, "Application rejected.") {
        repository.rejectApplication(id, reason).onSuccess { removeApplication(id) }
    }

    fun approveListing(id: Long) = act(id, "Listing approved. It's live in the feed.") {
        repository.approveListing(id).onSuccess { removeListing(id) }
    }

    fun rejectListing(id: Long, reason: String) = act(id, "Listing sent back to the agent.") {
        repository.rejectListing(id, reason).onSuccess { removeListing(id) }
    }

    fun resolveReport(id: Long, actionTaken: Boolean, notes: String?, takeDownListing: Boolean) =
        act(id, if (actionTaken) "Report resolved." else "Report dismissed.") {
            repository.resolveReport(id, actionTaken, notes, takeDownListing).onSuccess {
                _uiState.update { s -> s.copy(queues = s.queues.copy(reports = s.queues.reports.filterNot { it.id == id })) }
                // Taking a listing down changes the flagged list too.
                if (takeDownListing) load()
            }
        }

    fun messageShown() = _uiState.update { it.copy(message = null) }

    private fun removeApplication(id: Long) =
        _uiState.update { s -> s.copy(queues = s.queues.copy(applications = s.queues.applications.filterNot { it.id == id })) }

    private fun removeListing(id: Long) =
        _uiState.update { s -> s.copy(queues = s.queues.copy(listings = s.queues.listings.filterNot { it.id == id })) }

    private fun act(id: Long, successMessage: String, block: suspend () -> Result<Unit>) {
        if (id in _uiState.value.busy) return
        _uiState.update { it.copy(busy = it.busy + id) }
        viewModelScope.launch {
            val result = block()
            _uiState.update {
                it.copy(
                    busy = it.busy - id,
                    message = result.fold({ successMessage }, { e -> e.userMessage("That didn't go through. Please try again.") })
                )
            }
        }
    }
}
