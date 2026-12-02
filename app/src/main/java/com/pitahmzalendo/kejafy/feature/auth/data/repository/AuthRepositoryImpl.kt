package com.pitahmzalendo.kejafy.feature.auth.data.repository

import android.content.SharedPreferences
import com.pitahmzalendo.kejafy.core.auth.AuthRepository
import com.pitahmzalendo.kejafy.core.auth.AuthUser
import com.pitahmzalendo.kejafy.core.auth.UserRole
import com.pitahmzalendo.kejafy.core.network.SessionCookieJar
import com.pitahmzalendo.kejafy.feature.auth.data.remote.AuthApi
import com.pitahmzalendo.kejafy.feature.auth.data.remote.dto.AuthUserDto
import com.pitahmzalendo.kejafy.feature.auth.data.remote.dto.GoogleSignInRequestDto

class AuthRepositoryImpl(
    private val api: AuthApi,
    private val cookieJar: SessionCookieJar,
    private val prefs: SharedPreferences
) : AuthRepository {

    // A session cookie alone doesn't mean signed in: the backend hands one
    // out on unauthenticated requests too. Only a successful sign-in counts.
    override fun isSignedIn(): Boolean =
        prefs.getBoolean(KEY_SIGNED_IN, false) && cookieJar.hasCookies()

    override suspend fun signInWithGoogle(idToken: String): Result<AuthUser> = runCatching {
        api.signInWithGoogle(GoogleSignInRequestDto(idToken)).toDomain()
            .also { prefs.edit().putBoolean(KEY_SIGNED_IN, true).apply() }
    }

    override suspend fun getAuthenticatedUser(): Result<AuthUser> = runCatching {
        api.getMe().toDomain()
    }

    override suspend fun logout(): Result<Unit> = runCatching {
        try {
            api.logout()
        } finally {
            // Sign out locally even if the server call fails.
            prefs.edit().remove(KEY_SIGNED_IN).apply()
            cookieJar.clear()
        }
        Unit
    }

    override fun onSessionRejected(): Boolean {
        if (!prefs.getBoolean(KEY_SIGNED_IN, false)) return false
        prefs.edit().remove(KEY_SIGNED_IN).apply()
        cookieJar.clear()
        return true
    }

    private companion object {
        const val KEY_SIGNED_IN = "signed_in"
    }

    private fun AuthUserDto.toDomain() = AuthUser(
        id = id,
        email = email,
        firstName = firstName.orEmpty(),
        lastName = lastName.orEmpty(),
        role = UserRole.entries.firstOrNull { it.name == role } ?: UserRole.CUSTOMER
    )
}
