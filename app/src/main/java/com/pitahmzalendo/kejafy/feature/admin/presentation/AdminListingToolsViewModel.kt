package com.pitahmzalendo.kejafy.feature.admin.presentation

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pitahmzalendo.kejafy.core.network.httpCode
import com.pitahmzalendo.kejafy.core.network.userMessage
import com.pitahmzalendo.kejafy.feature.admin.domain.AdminRepository
import com.pitahmzalendo.kejafy.feature.admin.domain.VerificationEvent
import com.pitahmzalendo.kejafy.feature.admin.domain.VerificationEvidence
import com.pitahmzalendo.kejafy.feature.agent.data.MediaUploader
import com.pitahmzalendo.kejafy.feature.agent.domain.model.AgentListing
import com.pitahmzalendo.kejafy.feature.agent.domain.model.EnvironmentRatings
import com.pitahmzalendo.kejafy.feature.agent.domain.model.ListingStatus
import com.pitahmzalendo.kejafy.feature.agent.domain.model.UploadPurpose
import com.pitahmzalendo.kejafy.feature.listings.domain.model.EnvironmentScore
import com.pitahmzalendo.kejafy.feature.listings.domain.model.VerificationLevel
import com.pitahmzalendo.kejafy.feature.listings.domain.repository.ListingRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** A file attached to a verification, uploaded as soon as it's picked. */
data class EvidenceDocument(
    val key: Int,
    val name: String,
    val reference: String? = null,
    val progress: Float = 0f,
    val error: String? = null
) {
    val isUploading get() = reference == null && error == null
}

data class VerifyForm(
    val level: VerificationLevel = VerificationLevel.DOCUMENTS_CHECKED,
    val evidence: Set<VerificationEvidence> = emptySet(),
    val notes: String = "",
    val documents: List<EvidenceDocument> = emptyList()
) {
    /** Why the form can't be sent yet, or null when it can. */
    val problem: String?
        get() = when {
            evidence.isEmpty() -> "Tick what this verification is based on."
            level == VerificationLevel.INSPECTED && VerificationEvidence.SITE_VISIT !in evidence ->
                "\"Inspected\" needs a site visit."
            VerificationEvidence.OTHER in evidence && notes.isBlank() -> "Explain \"Other\" in the notes."
            documents.any { it.isUploading } -> "Wait for the documents to finish uploading."
            documents.any { it.error != null } -> "Remove the documents that failed to upload."
            else -> null
        }
}

sealed interface ToolsDialog {
    data object Verify : ToolsDialog
    data object Revoke : ToolsDialog
    data object Archive : ToolsDialog
}

data class AdminListingToolsUiState(
    val isLoading: Boolean = true,
    val error: String? = null,
    val notAllowed: Boolean = false,
    val title: String = "",
    /** Null until an admin action tells us; a listing opened from the feed is live. */
    val status: ListingStatus? = null,
    val verification: VerificationLevel? = null,
    val savedRatings: EnvironmentRatings = EnvironmentRatings(),
    val ratings: EnvironmentRatings = EnvironmentRatings(),
    val history: List<VerificationEvent> = emptyList(),
    /** The seller's user id; the public feed doesn't carry it, so it's known after an admin action. */
    val sellerId: Long? = null,
    val historyError: String? = null,
    val dialog: ToolsDialog? = null,
    val form: VerifyForm = VerifyForm(),
    val isSaving: Boolean = false,
    val dialogError: String? = null,
    val message: String? = null
) {
    val ratingsChanged get() = ratings != savedRatings
    val isArchived get() = status == ListingStatus.ARCHIVED
}

/** Admin: verify or revoke, set official area scores and force-archive one listing. */
class AdminListingToolsViewModel(
    private val adminRepository: AdminRepository,
    private val listingRepository: ListingRepository,
    private val uploader: MediaUploader
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminListingToolsUiState())
    val uiState: StateFlow<AdminListingToolsUiState> = _uiState.asStateFlow()

    private val _openUrl = MutableSharedFlow<String>()
    /** A signed link to a private document, to open in the browser. */
    val openUrl: SharedFlow<String> = _openUrl

    private var nextKey = 0
    private var listingId = 0L

    /** Opens the tools for [id]; a different listing starts from a clean slate. */
    fun start(id: Long) {
        if (id == listingId && _uiState.value.error == null && !_uiState.value.isLoading) return
        if (id != listingId) _uiState.value = AdminListingToolsUiState()
        listingId = id
        load()
    }

    fun load() {
        _uiState.update { it.copy(isLoading = true, error = null, notAllowed = false) }
        viewModelScope.launch {
            listingRepository.getListing(listingId)
                .onSuccess { listing ->
                    val ratings = listing.environmentScore.toRatings()
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            title = listing.title,
                            status = ListingStatus.PUBLISHED,
                            verification = listing.verification,
                            savedRatings = ratings,
                            ratings = ratings
                        )
                    }
                }
                .onFailure { e -> _uiState.update { it.copy(isLoading = false, error = e.userMessage()) } }
            loadHistory()
        }
    }

    private suspend fun loadHistory() {
        adminRepository.verificationHistory(listingId)
            .onSuccess { history -> _uiState.update { it.copy(history = history, historyError = null) } }
            .onFailure { e ->
                val notAllowed = e.httpCode == 401 || e.httpCode == 403
                _uiState.update { it.copy(notAllowed = notAllowed, historyError = e.userMessage("Couldn't load the history.")) }
            }
    }

    fun open(dialog: ToolsDialog) = _uiState.update {
        it.copy(
            dialog = dialog,
            dialogError = null,
            // Re-verifying starts from the current level, e.g. to upgrade to Inspected.
            form = if (dialog == ToolsDialog.Verify) VerifyForm(level = it.verification ?: VerificationLevel.DOCUMENTS_CHECKED) else it.form
        )
    }

    fun close() = _uiState.update { if (it.isSaving) it else it.copy(dialog = null, dialogError = null) }

    fun editForm(change: (VerifyForm) -> VerifyForm) = _uiState.update { it.copy(form = change(it.form), dialogError = null) }

    fun addDocument(uri: Uri, name: String) {
        if (_uiState.value.form.documents.size >= 10) {
            _uiState.update { it.copy(dialogError = "At most 10 documents.") }
            return
        }
        val key = nextKey++
        editForm { it.copy(documents = it.documents + EvidenceDocument(key, name)) }
        viewModelScope.launch {
            runCatching {
                uploader.upload(UploadPurpose.VERIFICATION_EVIDENCE, uri) { p -> updateDocument(key) { it.copy(progress = p) } }
            }
                .onSuccess { ref -> updateDocument(key) { it.copy(reference = ref, progress = 1f) } }
                .onFailure { e -> updateDocument(key) { it.copy(error = e.userMessage("Upload failed. Use a JPG, PNG, WebP or PDF under 15 MB.")) } }
        }
    }

    fun removeDocument(key: Int) = editForm { f -> f.copy(documents = f.documents.filterNot { it.key == key }) }

    private fun updateDocument(key: Int, change: (EvidenceDocument) -> EvidenceDocument) = _uiState.update { s ->
        s.copy(form = s.form.copy(documents = s.form.documents.map { if (it.key == key) change(it) else it }))
    }

    fun verify() {
        val form = _uiState.value.form
        form.problem?.let { problem -> _uiState.update { it.copy(dialogError = problem) }; return }
        run("Listing verified as ${form.level.label}.") {
            adminRepository.verifyListing(
                listingId,
                form.level,
                form.evidence,
                form.documents.mapNotNull { it.reference },
                form.notes.trim().ifBlank { null }
            )
        }
    }

    fun revoke(reason: String, misleading: Boolean) {
        if (reason.isBlank()) {
            _uiState.update { it.copy(dialogError = "Give a reason; it goes in the audit trail.") }
            return
        }
        run(if (misleading) "Verification removed. The seller got a strike." else "Verification removed.") {
            adminRepository.revokeVerification(listingId, reason.trim(), misleading)
        }
    }

    fun archive() = run("Listing taken down. It's no longer in the feed.") { adminRepository.archiveListing(listingId) }

    fun editRatings(ratings: EnvironmentRatings) = _uiState.update { it.copy(ratings = ratings) }

    fun resetRatings() = _uiState.update { it.copy(ratings = it.savedRatings) }

    fun saveRatings() = run("Official area scores saved.") {
        adminRepository.setEnvironmentProfile(listingId, _uiState.value.ratings)
    }

    fun openDocument(reference: String) {
        viewModelScope.launch {
            adminRepository.privateFileUrl(reference)
                .onSuccess { _openUrl.emit(it) }
                .onFailure { e -> _uiState.update { it.copy(message = e.userMessage("Couldn't open the document.")) } }
        }
    }

    fun messageShown() = _uiState.update { it.copy(message = null) }

    private fun run(success: String, block: suspend () -> Result<AgentListing>) {
        if (_uiState.value.isSaving) return
        _uiState.update { it.copy(isSaving = true, dialogError = null) }
        viewModelScope.launch {
            block()
                .onSuccess { listing ->
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            dialog = null,
                            message = success,
                            title = listing.title.ifBlank { it.title },
                            sellerId = listing.agentId ?: it.sellerId,
                            status = listing.status,
                            verification = listing.verification,
                            savedRatings = listing.environment,
                            ratings = listing.environment
                        )
                    }
                    loadHistory()
                }
                .onFailure { e ->
                    val msg = e.userMessage("Couldn't save. Please try again.")
                    _uiState.update { if (it.dialog != null) it.copy(isSaving = false, dialogError = msg) else it.copy(isSaving = false, message = msg) }
                }
        }
    }

    private fun EnvironmentScore?.toRatings() = EnvironmentRatings(
        noise = this?.noise?.score,
        floodRisk = this?.floodRisk?.score,
        roadAccess = this?.roadAccess?.score,
        security = this?.security?.score,
        water = this?.utilities?.score,
        power = this?.power?.score
    )
}
