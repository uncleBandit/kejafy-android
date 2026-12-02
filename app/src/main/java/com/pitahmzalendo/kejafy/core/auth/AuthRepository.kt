package com.pitahmzalendo.kejafy.core.auth

interface AuthRepository {
    /** True if a backend session is stored; it may still have expired server-side. */
    fun isSignedIn(): Boolean
    suspend fun signInWithGoogle(idToken: String): Result<AuthUser>
    suspend fun getAuthenticatedUser(): Result<AuthUser>
    suspend fun logout(): Result<Unit>

    /**
     * The server no longer recognises our session (e.g. after a backend
     * restart). Forgets it locally; returns true if we thought we were signed in.
     */
    fun onSessionRejected(): Boolean
}
