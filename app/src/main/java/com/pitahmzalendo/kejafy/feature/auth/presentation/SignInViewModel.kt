package com.pitahmzalendo.kejafy.feature.auth.presentation

import android.content.Context
import android.util.Log
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pitahmzalendo.kejafy.feature.auth.data.GoogleCredentialClient
import com.pitahmzalendo.kejafy.feature.auth.domain.usecase.SignInWithGoogleUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException

class SignInViewModel(
    private val googleCredentialClient: GoogleCredentialClient,
    private val signInWithGoogleUseCase: SignInWithGoogleUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(SignInUiState())
    val uiState: StateFlow<SignInUiState> = _uiState.asStateFlow()

    /** [activityContext] is only used to show Google's sign-in sheet; it isn't kept. */
    fun signInWithGoogle(activityContext: Context) {
        if (_uiState.value.isLoading) return
        Log.i(TAG, "Starting Google sign-in")
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        viewModelScope.launch {
            val idToken = try {
                googleCredentialClient.getIdToken(activityContext)
            } catch (e: GetCredentialCancellationException) {
                // The user closed the sheet; not worth an error message, but log
                // it since a misconfigured OAuth client can surface this way too.
                Log.i(TAG, "Google sign-in cancelled: ${e.message}")
                _uiState.update { it.copy(isLoading = false) }
                return@launch
            } catch (e: NoCredentialException) {
                fail("No Google account found on this device. Add one in Settings and try again.", e)
                return@launch
            } catch (e: GetCredentialException) {
                fail("Google sign-in failed. Please try again.", e)
                return@launch
            } catch (e: IllegalStateException) {
                fail(e.message ?: "Google sign-in failed.", e)
                return@launch
            }

            signInWithGoogleUseCase(idToken)
                .onSuccess { _uiState.update { it.copy(isLoading = false, isSignedIn = true) } }
                .onFailure { e ->
                    val message = if (e is HttpException && e.code() == 401) {
                        "KejaFy couldn't verify your Google account."
                    } else {
                        "Couldn't reach KejaFy. Check your connection and try again."
                    }
                    fail(message, e)
                }
        }
    }

    /** After signing out elsewhere (Profile), so screens stop treating the user as signed in. */
    fun signedOut() = _uiState.update { SignInUiState() }

    private fun fail(message: String, cause: Throwable) {
        Log.w(TAG, message, cause)
        _uiState.update { it.copy(isLoading = false, errorMessage = message) }
    }

    private companion object {
        const val TAG = "SignInViewModel"
    }
}
