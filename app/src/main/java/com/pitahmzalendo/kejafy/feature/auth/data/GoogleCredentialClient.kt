package com.pitahmzalendo.kejafy.feature.auth.data

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential

/**
 * Shows the "Sign in with Google" sheet and returns the Google ID token.
 *
 * [serverClientId] must be the backend's web OAuth client ID, not an
 * Android client ID: it becomes the token's audience, which the backend
 * verifies.
 */
class GoogleCredentialClient(private val serverClientId: String) {

    /** [activityContext] must be an Activity; the sheet is shown over it. */
    suspend fun getIdToken(activityContext: Context): String {
        check(serverClientId.isNotBlank()) {
            "Google sign-in isn't configured: set kejafy.googleServerClientId in local.properties"
        }

        val request = GetCredentialRequest.Builder()
            .addCredentialOption(GetSignInWithGoogleOption.Builder(serverClientId).build())
            .build()

        val credential = CredentialManager.create(activityContext)
            .getCredential(activityContext, request)
            .credential

        check(credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
            "Unexpected credential type returned by Google sign-in"
        }
        return GoogleIdTokenCredential.createFrom(credential.data).idToken
    }
}
