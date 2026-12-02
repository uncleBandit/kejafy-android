package com.pitahmzalendo.kejafy.feature.profile.presentation

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pitahmzalendo.kejafy.core.network.userMessage
import com.pitahmzalendo.kejafy.feature.agent.data.MediaTools
import com.pitahmzalendo.kejafy.feature.agent.domain.model.UploadPurpose
import com.pitahmzalendo.kejafy.feature.agent.domain.repository.AgentRepository
import com.pitahmzalendo.kejafy.feature.profile.domain.AccountRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EditProfileUiState(
    val isLoading: Boolean = true,
    val firstName: String = "",
    val lastName: String = "",
    val email: String = "",
    val phone: String = "",
    val avatarUrl: String? = null,
    val isUploadingPhoto: Boolean = false,
    val isSaving: Boolean = false,
    val message: String? = null,
    val saved: Boolean = false
) {
    val canSave get() = firstName.isNotBlank() && lastName.isNotBlank() && !isSaving && !isUploadingPhoto &&
        (phone.isBlank() || Regex("^\\+?[0-9]{7,15}$").matches(phone))
}

class EditProfileViewModel(
    private val accountRepository: AccountRepository,
    private val uploads: AgentRepository,
    private val mediaTools: MediaTools
) : ViewModel() {

    private val _uiState = MutableStateFlow(EditProfileUiState())
    val uiState: StateFlow<EditProfileUiState> = _uiState.asStateFlow()

    fun load() {
        _uiState.value = EditProfileUiState()
        viewModelScope.launch {
            accountRepository.getProfile()
                .onSuccess { p ->
                    _uiState.value = EditProfileUiState(
                        isLoading = false, firstName = p.firstName, lastName = p.lastName,
                        email = p.email, phone = p.phoneNumber.orEmpty(), avatarUrl = p.avatarUrl
                    )
                }
                .onFailure { e -> _uiState.update { it.copy(isLoading = false, message = e.userMessage()) } }
        }
    }

    fun edit(transform: (EditProfileUiState) -> EditProfileUiState) = _uiState.update(transform)

    fun changePhoto(uri: Uri) {
        _uiState.update { it.copy(isUploadingPhoto = true) }
        viewModelScope.launch {
            runCatching {
                val jpeg = mediaTools.photoAsJpeg(uri)
                uploads.upload(UploadPurpose.AVATAR, jpeg, "image/jpeg").getOrThrow()
            }
                .onSuccess { url -> _uiState.update { it.copy(isUploadingPhoto = false, avatarUrl = url) } }
                .onFailure { e -> _uiState.update { it.copy(isUploadingPhoto = false, message = e.userMessage("The photo didn't upload.")) } }
        }
    }

    fun save() {
        val s = _uiState.value
        if (!s.canSave) return
        _uiState.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            accountRepository.updateProfile(s.firstName, s.lastName, s.phone, s.avatarUrl)
                .onSuccess { _uiState.update { it.copy(isSaving = false, saved = true) } }
                .onFailure { e -> _uiState.update { it.copy(isSaving = false, message = e.userMessage("Couldn't save your profile.")) } }
        }
    }

    fun messageShown() = _uiState.update { it.copy(message = null) }
}
