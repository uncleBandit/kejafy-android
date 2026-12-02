package com.pitahmzalendo.kejafy.feature.auth.domain.usecase

import com.pitahmzalendo.kejafy.core.auth.AuthRepository
import com.pitahmzalendo.kejafy.core.auth.AuthUser

class SignInWithGoogleUseCase(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(idToken: String): Result<AuthUser> =
        repository.signInWithGoogle(idToken)
}
