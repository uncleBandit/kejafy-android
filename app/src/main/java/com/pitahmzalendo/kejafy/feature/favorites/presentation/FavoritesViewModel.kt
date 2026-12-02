package com.pitahmzalendo.kejafy.feature.favorites.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pitahmzalendo.kejafy.feature.favorites.domain.repository.FavoriteRepository
import com.pitahmzalendo.kejafy.feature.favorites.domain.repository.SavedListing
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FavoritesViewModel(private val repository: FavoriteRepository) : ViewModel() {

    val uiState: StateFlow<FavoritesUiState> = repository.saved
        .map { FavoritesUiState(isLoading = false, saved = it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), FavoritesUiState())

    val savedIds: StateFlow<Set<Long>> = repository.savedIds
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptySet())

    /** Save, or un-save if already saved. */
    fun toggle(listing: SavedListing) {
        viewModelScope.launch {
            if (listing.listingId in savedIds.value) repository.remove(listing.listingId) else repository.save(listing)
        }
    }

    fun remove(listingId: Long) {
        viewModelScope.launch { repository.remove(listingId) }
    }
}
