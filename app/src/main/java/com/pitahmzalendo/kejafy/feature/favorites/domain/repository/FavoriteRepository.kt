package com.pitahmzalendo.kejafy.feature.favorites.domain.repository

import kotlinx.coroutines.flow.Flow

data class SavedListing(
    val listingId: Long,
    val title: String?,
    val neighbourhood: String?,
    val priceLabel: String?,
    val thumbnailUrl: String?,
    val isLocked: Boolean
)

/** Saved homes live on the device (the backend has no saved list). */
interface FavoriteRepository {
    val saved: Flow<List<SavedListing>>
    val savedIds: Flow<Set<Long>>
    suspend fun save(listing: SavedListing)
    suspend fun remove(listingId: Long)
}
