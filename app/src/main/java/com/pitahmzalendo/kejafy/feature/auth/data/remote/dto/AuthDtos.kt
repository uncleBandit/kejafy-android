package com.pitahmzalendo.kejafy.feature.auth.data.remote.dto

data class GoogleSignInRequestDto(
    val idToken: String
)

data class AuthUserDto(
    val id: Long,
    val email: String,
    val firstName: String?,
    val lastName: String?,
    val role: String
)
