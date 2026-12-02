package com.pitahmzalendo.kejafy.feature.listings.data.repository

import com.pitahmzalendo.kejafy.feature.listings.data.mapper.toDomain
import com.pitahmzalendo.kejafy.feature.listings.data.remote.ListingApi
import com.pitahmzalendo.kejafy.feature.listings.domain.model.ListingComment
import com.pitahmzalendo.kejafy.feature.listings.domain.model.ListingFilters
import com.pitahmzalendo.kejafy.feature.listings.domain.model.PagedResult
import com.pitahmzalendo.kejafy.feature.listings.domain.model.PropertyListing
import com.pitahmzalendo.kejafy.feature.listings.domain.model.ReportReason
import com.pitahmzalendo.kejafy.feature.listings.data.remote.CreateCommentDto
import com.pitahmzalendo.kejafy.feature.listings.data.remote.CreateReportDto
import retrofit2.HttpException
import retrofit2.Response
import com.pitahmzalendo.kejafy.feature.listings.domain.repository.ListingRepository

class ListingRepositoryImpl(
    private val api: ListingApi
) : ListingRepository {

    override suspend fun getListing(id: Long): Result<PropertyListing> {
        return runCatching {
            api.getListing(id).toDomain()
        }
    }

    override suspend fun getRecommendedListings(cursor: String?): Result<PagedResult<PropertyListing>> {
        return runCatching {
            api.getFeed(page = cursor?.toIntOrNull()).toDomain { it.toDomain() }
        }
    }

    override suspend fun searchListings(
        filters: ListingFilters,
        cursor: String?
    ): Result<PagedResult<PropertyListing>> {
        return runCatching {
            val location = filters.location
            api.searchListings(
                purpose = filters.listingType?.let { "FOR_$it" },
                // The backend filters on a single property type.
                propertyType = filters.propertyTypes.singleOrNull()?.name,
                minPrice = filters.minPrice,
                maxPrice = filters.maxPrice,
                minBedrooms = filters.bedrooms,
                minBathrooms = filters.bathrooms,
                neighbourhood = filters.neighbourhood?.takeIf { it.isNotBlank() } ?: location?.query,
                latitude = location?.latitude,
                longitude = location?.longitude,
                // radiusKm is rejected unless lat and lng are both sent.
                radiusKm = location?.radiusKm,
                sort = filters.sort.name,
                page = cursor?.toIntOrNull()
            ).toDomain { it.toDomain() }
        }
    }

    override suspend fun getComments(listingId: Long): Result<List<ListingComment>> {
        return runCatching {
            api.getComments(listingId).items.filterNot { it.deleted }.map { it.toDomain() }
        }
    }

    override suspend fun setLiked(listingId: Long, liked: Boolean): Result<Unit> = runCatching {
        (if (liked) api.like(listingId) else api.unlike(listingId)).orThrow()
    }

    override suspend fun postComment(listingId: Long, body: String, parentId: Long?): Result<ListingComment> = runCatching {
        api.postComment(listingId, CreateCommentDto(body.trim(), parentId)).toDomain()
    }

    override suspend fun reportListing(listingId: Long, reason: ReportReason, details: String?): Result<Unit> = runCatching {
        api.reportListing(listingId, CreateReportDto(reason.name, details?.trim()?.ifBlank { null })).orThrow()
    }

    private fun Response<Unit>.orThrow() {
        if (!isSuccessful) throw HttpException(this)
    }
}
