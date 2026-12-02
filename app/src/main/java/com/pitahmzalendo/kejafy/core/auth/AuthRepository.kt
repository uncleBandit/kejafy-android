package com.pitahmzalendo.kejafy.core.auth

interface AuthRepository {
    /** True if a backend session is stored; it may still have expired server-side. */
    fun isSignedIn(): Boolean
    suspend fun signInWithGoogle(idToken: String): Result<AuthUser>
    suspend fun getAuthenticatedUser(): Result<AuthUser>
    suspend fun logout(): Result<Unit>
}
