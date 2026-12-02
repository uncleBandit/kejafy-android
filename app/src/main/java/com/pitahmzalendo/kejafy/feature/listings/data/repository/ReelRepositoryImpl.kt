package com.pitahmzalendo.kejafy.feature.listings.data.repository

import com.pitahmzalendo.kejafy.feature.listings.data.mapper.toReel
import com.pitahmzalendo.kejafy.feature.listings.data.remote.ReelApi
import com.pitahmzalendo.kejafy.feature.listings.domain.model.ListingType
import com.pitahmzalendo.kejafy.feature.listings.domain.model.PagedResult
import com.pitahmzalendo.kejafy.feature.listings.domain.model.PropertyReel
import com.pitahmzalendo.kejafy.feature.listings.domain.repository.ReelRepository

class ReelRepositoryImpl(
    private val api: ReelApi
) : ReelRepository {

    override suspend fun getFeed(cursor: String?, listingType: ListingType?): Result<PagedResult<PropertyReel>> {
        return runCatching {
            val pageNumber = cursor?.toIntOrNull()
            val page = if (listingType == null) api.getFeed(page = pageNumber)
            else api.getFilteredFeed(purpose = "FOR_${listingType.name}", page = pageNumber)
            PagedResult(
                data = page.items.mapNotNull { it.toReel() },
                nextCursor = if (page.hasMore) (page.pageNumber + 1).toString() else null,
                hasMore = page.hasMore
            )
        }
    }
}
