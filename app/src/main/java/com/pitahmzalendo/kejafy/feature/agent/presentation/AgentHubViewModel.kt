package com.pitahmzalendo.kejafy.feature.agent.presentation

import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pitahmzalendo.kejafy.core.auth.AuthRepository
import com.pitahmzalendo.kejafy.core.auth.UserRole
import com.pitahmzalendo.kejafy.core.network.httpCode
import com.pitahmzalendo.kejafy.core.network.userMessage
import com.pitahmzalendo.kejafy.feature.agent.data.MediaTools
import com.pitahmzalendo.kejafy.feature.agent.domain.model.AgentListing
import com.pitahmzalendo.kejafy.feature.agent.domain.model.ApplicationStatus
import com.pitahmzalendo.kejafy.feature.agent.domain.model.ListingStatus
import com.pitahmzalendo.kejafy.feature.agent.domain.model.UploadPurpose
import com.pitahmzalendo.kejafy.feature.agent.domain.repository.AgentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface AgentHubContent {
    data object Loading : AgentHubContent
    data object SignInNeeded : AgentHubContent
    data class Error(val message: String) : AgentHubContent
    /** Not an agent yet; [previousRejection] is set when an earlier application was turned down. */
    data class Apply(val previousRejection: String?) : AgentHubContent
    data object UnderReview : AgentHubContent
    /** Approved, but this sign-in still carries the old role until the user signs in again. */
    data object ApprovedSignInAgain : AgentHubContent
    data class Dashboard(val listings: List<AgentListing>) : AgentHubContent
}

enum class ListingFilter(val label: String, val statuses: Set<ListingStatus>?) {
    All("All", null),
    Live("Live", setOf(ListingStatus.PUBLISHED)),
    InReview("In review", setOf(ListingStatus.PENDING_REVIEW)),
    Drafts("Drafts", setOf(ListingStatus.DRAFT, ListingStatus.REJECTED)),
    Archived("Archived", setOf(ListingStatus.ARCHIVED))
}

data class ApplicationForm(
    val idNumber: String = "",
    val idFront: Uri? = null,
    val idBack: Uri? = null,
    val selfie: Uri? = null
) {
    val isComplete get() = idNumber.trim().length >= 6 && idFront != null && selfie != null
}

data class AgentHubUiState(
    val content: AgentHubContent = AgentHubContent.Loading,
    val form: ApplicationForm = ApplicationForm(),
    val isSubmitting: Boolean = false,
    val submitProgress: String? = null,
    val filter: ListingFilter = ListingFilter.All,
    val message: String? = null
)

class AgentHubViewModel(
    private val authRepository: AuthRepository,
    private val agentRepository: AgentRepository,
    private val mediaTools: MediaTools
) : ViewModel() {

    private val _uiState = MutableStateFlow(AgentHubUiState())
    val uiState: StateFlow<AgentHubUiState> = _uiState.asStateFlow()

    fun load() {
        if (!authRepository.isSignedIn()) {
            _uiState.update { it.copy(content = AgentHubContent.SignInNeeded) }
            return
        }
        if (_uiState.value.content !is AgentHubContent.Dashboard) {
            _uiState.update { it.copy(content = AgentHubContent.Loading) }
        }
        viewModelScope.launch {
            val user = authRepository.getAuthenticatedUser().getOrElse { error ->
                _uiState.update {
                    it.copy(content = if (error.httpCode == 401) AgentHubContent.SignInNeeded else AgentHubContent.Error(error.userMessage()))
                }
                return@launch
            }
            if (user.role == UserRole.AGENT || user.role == UserRole.ADMIN) {
                agentRepository.getMyListings()
                    .onSuccess { listings -> _uiState.update { it.copy(content = AgentHubContent.Dashboard(listings)) } }
                    .onFailure { error -> _uiState.update { it.copy(content = AgentHubContent.Error(error.userMessage())) } }
                return@launch
            }
            agentRepository.getMyApplication()
                .onSuccess { application ->
                    val content = when (application?.status) {
                        null -> AgentHubContent.Apply(previousRejection = null)
                        ApplicationStatus.PENDING -> AgentHubContent.UnderReview
                        ApplicationStatus.REJECTED -> AgentHubContent.Apply(previousRejection = application.rejectionReason ?: "No reason given.")
                        ApplicationStatus.APPROVED -> AgentHubContent.ApprovedSignInAgain
                    }
                    _uiState.update { it.copy(content = content) }
                }
                .onFailure { error -> _uiState.update { it.copy(content = AgentHubContent.Error(error.userMessage())) } }
        }
    }

    fun updateForm(transform: (ApplicationForm) -> ApplicationForm) = _uiState.update { it.copy(form = transform(it.form)) }

    fun submitApplication() {
        val form = _uiState.value.form
        if (!form.isComplete || _uiState.value.isSubmitting) return
        _uiState.update { it.copy(isSubmitting = true) }
        viewModelScope.launch {
            try {
                suspend fun uploadPhoto(uri: Uri, label: String): String {
                    _uiState.update { it.copy(submitProgress = "Uploading $label…") }
                    val jpeg = mediaTools.photoAsJpeg(uri)
                    return agentRepository.upload(UploadPurpose.KYC_DOCUMENT, jpeg, "image/jpeg").getOrThrow()
                }
                val front = uploadPhoto(form.idFront!!, "ID front")
                val back = form.idBack?.let { uploadPhoto(it, "ID back") }
                val selfie = uploadPhoto(form.selfie!!, "selfie")
                _uiState.update { it.copy(submitProgress = "Sending application…") }
                agentRepository.apply(form.idNumber.trim(), front, back, selfie).getOrThrow()
                _uiState.update {
                    it.copy(isSubmitting = false, submitProgress = null, form = ApplicationForm(), content = AgentHubContent.UnderReview)
                }
            } catch (e: Exception) {
                Log.w(TAG, "Agent application failed", e)
                _uiState.update {
                    it.copy(isSubmitting = false, submitProgress = null, message = e.userMessage("Couldn't send your application."))
                }
            }
        }
    }

    fun newSelfieUri(): Uri = mediaTools.newCaptureUri("jpg")

    fun setFilter(filter: ListingFilter) = _uiState.update { it.copy(filter = filter) }

    fun messageShown() = _uiState.update { it.copy(message = null) }

    private companion object {
        const val TAG = "AgentHubViewModel"
    }
}
