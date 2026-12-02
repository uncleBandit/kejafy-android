package com.pitahmzalendo.kejafy.feature.favorites.presentation

import com.pitahmzalendo.kejafy.feature.favorites.domain.repository.SavedListing

data class FavoritesUiState(
    val isLoading: Boolean = true,
    val saved: List<SavedListing> = emptyList()
)
