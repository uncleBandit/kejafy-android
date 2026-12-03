package com.pitahmzalendo.kejafy.feature.profile.presentation

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pitahmzalendo.kejafy.core.auth.AuthRepository
import com.pitahmzalendo.kejafy.core.auth.UserRole
import com.pitahmzalendo.kejafy.feature.profile.domain.AccountRepository
import com.pitahmzalendo.kejafy.feature.profile.domain.Membership
import com.pitahmzalendo.kejafy.feature.profile.domain.UserProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException

data class ProfileUiState(
    val isSignedIn: Boolean = false,
    val isLoading: Boolean = false,
    val user: UserProfile? = null,
    val membership: Membership? = null,
    val message: String? = null
)

class ProfileViewModel(
    private val authRepository: AuthRepository,
    private val accountRepository: AccountRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    /** Called whenever the tab is shown; sign-in may have changed elsewhere. */
    fun refresh() {
        if (!authRepository.isSignedIn()) {
            _uiState.value = ProfileUiState(isSignedIn = false)
            return
        }
        _uiState.update { it.copy(isSignedIn = true, isLoading = it.user == null) }
        viewModelScope.launch {
            accountRepository.getProfile()
                .onSuccess { user ->
                    _uiState.update { it.copy(isLoading = false, user = user) }
                    // Only sellers have a plan; home seekers are free.
                    if (user.role == UserRole.AGENT) {
                        accountRepository.getMembership().onSuccess { m -> _uiState.update { it.copy(membership = m) } }
                    } else {
                        _uiState.update { it.copy(membership = null) }
                    }
                }
                .onFailure { error ->
                    if (error is HttpException && error.code() == 401) {
                        // The server session expired (e.g. after a backend restart).
                        authRepository.logout()
                        _uiState.value = ProfileUiState(isSignedIn = false, message = "Your session expired. Please sign in again.")
                    } else {
                        Log.w(TAG, "Couldn't load profile", error)
                        _uiState.update { it.copy(isLoading = false) }
                    }
                }
        }
    }

    fun signOut(onSignedOut: () -> Unit) {
        viewModelScope.launch {
            authRepository.logout()
            _uiState.value = ProfileUiState(isSignedIn = false)
            onSignedOut()
        }
    }

    fun showMessage(message: String) = _uiState.update { it.copy(message = message) }

    fun messageShown() = _uiState.update { it.copy(message = null) }

    private companion object {
        const val TAG = "ProfileViewModel"
    }
}
