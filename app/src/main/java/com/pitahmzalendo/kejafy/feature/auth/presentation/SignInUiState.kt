package com.pitahmzalendo.kejafy.feature.auth.presentation

data class SignInUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSignedIn: Boolean = false
)
