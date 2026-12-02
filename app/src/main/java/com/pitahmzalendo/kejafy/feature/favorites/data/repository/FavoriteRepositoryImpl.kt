package com.pitahmzalendo.kejafy.feature.favorites.data.repository

import com.pitahmzalendo.kejafy.core.database.FavoriteDao
import com.pitahmzalendo.kejafy.core.database.FavoriteEntity
import com.pitahmzalendo.kejafy.feature.favorites.domain.repository.FavoriteRepository
import com.pitahmzalendo.kejafy.feature.favorites.domain.repository.SavedListing
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FavoriteRepositoryImpl(private val dao: FavoriteDao) : FavoriteRepository {

    override val saved: Flow<List<SavedListing>> = dao.getAllFavorites().map { list ->
        list.map { SavedListing(it.listingId, it.title, it.neighbourhood, it.priceLabel, it.thumbnailUrl, it.isLocked) }
    }

    override val savedIds: Flow<Set<Long>> = dao.getFavoriteIds().map { it.toSet() }

    override suspend fun save(listing: SavedListing) = dao.insertFavorite(
        FavoriteEntity(listing.listingId, listing.title, listing.neighbourhood, listing.priceLabel, listing.thumbnailUrl, listing.isLocked)
    )

    override suspend fun remove(listingId: Long) = dao.deleteFavorite(listingId)
}
