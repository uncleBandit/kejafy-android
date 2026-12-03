package com.pitahmzalendo.kejafy.feature.admin.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pitahmzalendo.kejafy.core.network.httpCode
import com.pitahmzalendo.kejafy.core.network.userMessage
import com.pitahmzalendo.kejafy.feature.admin.domain.AdminRepository
import com.pitahmzalendo.kejafy.feature.admin.domain.Billing
import com.pitahmzalendo.kejafy.feature.profile.domain.FeaturedPackage
import com.pitahmzalendo.kejafy.feature.profile.domain.PlanOption
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Which editor dialog is open. A null original means "create". */
sealed interface BillingEditor {
    data object Settings : BillingEditor
    data class Plan(val original: PlanOption?) : BillingEditor
    data class Package(val original: FeaturedPackage?) : BillingEditor
}

data class AdminBillingUiState(
    val isLoading: Boolean = true,
    val error: String? = null,
    val notAllowed: Boolean = false,
    val billing: Billing? = null,
    val editor: BillingEditor? = null,
    val isSaving: Boolean = false,
    /** Shown inside the open editor, so a rejected save doesn't lose what was typed. */
    val editorError: String? = null,
    val message: String? = null
)

/** Admin: seller plans, the launch free period and featured packages. */
class AdminBillingViewModel(private val repository: AdminRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminBillingUiState())
    val uiState: StateFlow<AdminBillingUiState> = _uiState.asStateFlow()

    fun load() {
        _uiState.update { it.copy(isLoading = it.billing == null, error = null, notAllowed = false) }
        viewModelScope.launch {
            repository.loadBilling()
                .onSuccess { billing -> _uiState.update { it.copy(isLoading = false, billing = billing) } }
                .onFailure { e ->
                    val notAllowed = e.httpCode == 401 || e.httpCode == 403
                    _uiState.update { it.copy(isLoading = false, notAllowed = notAllowed, error = if (notAllowed) null else e.userMessage()) }
                }
        }
    }

    fun open(editor: BillingEditor) = _uiState.update { it.copy(editor = editor, editorError = null) }

    fun close() = _uiState.update { if (it.isSaving) it else it.copy(editor = null, editorError = null) }

    /** [freePeriodEndsAt] null ends the free period now. */
    fun saveSettings(freePeriodEndsAt: String?, freeListingLimit: Int) = save(
        success = if (freePeriodEndsAt == null) "Free period ended. Plan limits apply now." else "Billing settings saved."
    ) {
        repository.updateBillingSettings(freePeriodEndsAt, freeListingLimit).map { settings ->
            _uiState.update { s -> s.copy(billing = s.billing?.copy(settings = settings)) }
        }
    }

    fun savePlan(plan: PlanOption, isNew: Boolean) = save(if (isNew) "Plan ${plan.name} created." else "Plan ${plan.name} saved.") {
        repository.savePlan(plan, isNew).map { saved ->
            _uiState.update { s ->
                s.copy(billing = s.billing?.let { b -> b.copy(plans = upsert(b.plans, saved, { it.code }, { it.displayOrder })) })
            }
        }
    }

    fun savePackage(pkg: FeaturedPackage, isNew: Boolean) = save(if (isNew) "Package ${pkg.name} created." else "Package ${pkg.name} saved.") {
        repository.savePackage(pkg, isNew).map { saved ->
            _uiState.update { s ->
                s.copy(billing = s.billing?.let { b -> b.copy(packages = upsert(b.packages, saved, { it.code }, { it.displayOrder })) })
            }
        }
    }

    fun messageShown() = _uiState.update { it.copy(message = null) }

    private fun save(success: String, block: suspend () -> Result<Unit>) {
        if (_uiState.value.isSaving) return
        _uiState.update { it.copy(isSaving = true, editorError = null) }
        viewModelScope.launch {
            block()
                .onSuccess { _uiState.update { it.copy(isSaving = false, editor = null, message = success) } }
                .onFailure { e -> _uiState.update { it.copy(isSaving = false, editorError = e.userMessage("Couldn't save. Please try again.")) } }
        }
    }

    private fun <T> upsert(list: List<T>, item: T, key: (T) -> String, order: (T) -> Int): List<T> =
        (list.filterNot { key(it) == key(item) } + item).sortedBy(order)
}
