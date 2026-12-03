package com.pitahmzalendo.kejafy.feature.listings.data.repository

import com.pitahmzalendo.kejafy.feature.agent.domain.model.SellerType
import com.pitahmzalendo.kejafy.feature.listings.domain.model.SellerProfile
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
import com.pitahmzalendo.kejafy.feature.listings.domain.model.MyReport
import com.pitahmzalendo.kejafy.feature.listings.domain.model.ReportStatus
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

    override suspend fun deleteComment(listingId: Long, commentId: Long): Result<Unit> = runCatching {
        val response = api.deleteComment(listingId, commentId)
        if (!response.isSuccessful) throw retrofit2.HttpException(response)
    }

    override suspend fun postComment(listingId: Long, body: String, parentId: Long?): Result<ListingComment> = runCatching {
        api.postComment(listingId, CreateCommentDto(body.trim(), parentId)).toDomain()
    }

    override suspend fun reportListing(listingId: Long, reason: ReportReason, details: String?): Result<Unit> = runCatching {
        api.reportListing(listingId, CreateReportDto(reason.name, details?.trim()?.ifBlank { null })).orThrow()
    }

    override suspend fun reportAgent(agentId: Long, reason: ReportReason, details: String?): Result<Unit> = runCatching {
        api.reportAgent(agentId, CreateReportDto(reason.name, details?.trim()?.ifBlank { null })).orThrow()
    }

    override suspend fun getMyReports(): Result<List<MyReport>> = runCatching {
        api.getMyReports().items.map { dto ->
            val aboutSeller = dto.targetType == "AGENT"
            MyReport(
                id = dto.id,
                isAboutSeller = aboutSeller,
                listingId = dto.reportedListingId,
                subject = (if (aboutSeller) dto.reportedAgentName else dto.reportedListingTitle)
                    ?: if (aboutSeller) "A seller" else "A listing",
                reason = ReportReason.entries.firstOrNull { it.name == dto.reason } ?: ReportReason.OTHER,
                details = dto.details,
                status = ReportStatus.entries.firstOrNull { it.name == dto.status } ?: ReportStatus.PENDING,
                resolutionNotes = dto.resolutionNotes,
                createdAt = dto.createdAt,
                reviewedAt = dto.reviewedAt
            )
        }
    }

    override suspend fun getFeaturedListings(): Result<List<PropertyListing>> = runCatching {
        api.getFeatured().items.map { it.toDomain() }
    }

    override suspend fun getSeller(sellerId: Long): Result<SellerProfile> = runCatching {
        val dto = api.getSeller(sellerId)
        SellerProfile(
            id = dto.id,
            name = dto.name?.takeIf { it.isNotBlank() } ?: "KejaFy seller",
            avatarUrl = dto.avatarUrl,
            sellerType = dto.sellerType?.let { t -> SellerType.entries.firstOrNull { it.name == t } },
            memberSince = dto.memberSince?.let(::monthYear),
            liveListings = dto.liveListings,
            verifiedListings = dto.verifiedListings,
            isLocked = dto.locked
        )
    }

    override suspend fun getSellerListings(sellerId: Long, cursor: String?): Result<PagedResult<PropertyListing>> = runCatching {
        api.getSellerListings(sellerId, page = cursor?.toIntOrNull()).toDomain { it.toDomain() }
    }

    /** "2026-03-14" → "Mar 2026". */
    private fun monthYear(date: String): String? {
        val parts = date.split("-")
        val month = parts.getOrNull(1)?.toIntOrNull() ?: return null
        val name = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec").getOrNull(month - 1) ?: return null
        return "$name ${parts[0]}"
    }

    private fun Response<Unit>.orThrow() {
        if (!isSuccessful) throw HttpException(this)
    }
}
