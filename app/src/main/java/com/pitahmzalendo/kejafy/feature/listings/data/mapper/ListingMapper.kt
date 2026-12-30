package com.pitahmzalendo.kejafy.feature.listings.data.mapper

import com.pitahmzalendo.kejafy.feature.listings.domain.model.AgentSummary
import com.pitahmzalendo.kejafy.feature.listings.data.remote.dto.*
import com.pitahmzalendo.kejafy.feature.listings.domain.model.*
import java.math.BigDecimal

fun ListingFeedItemDto.toDomain(): PropertyListing {
    return PropertyListing(
        id = id,
        title = title ?: "Locked Listing",
        description = description,
        listingType = purpose.toListingType() ?: ListingType.RENT,
        propertyType = propertyType.toPropertyType() ?: PropertyType.APARTMENT,
        price = Money(priceAmount ?: BigDecimal.ZERO, priceCurrency ?: "KES"),
        location = PropertyLocation(
            latitude = latitude ?: 0.0,
            longitude = longitude ?: 0.0,
            neighbourhood = neighbourhood
        ),
        bedrooms = bedrooms,
        bathrooms = bathrooms,
        amenities = amenities.map { it.toDomain() },
        media = videos.map { it.toDomain() },
        environmentScore = environmentProfile?.toDomain(),
        agent = sellerId?.let { AgentSummary(it, sellerName.orEmpty(), phoneNumber = null, profileImageUrl = sellerAvatarUrl) },
        isLocked = locked,
        likeCount = likeCount,
        commentCount = commentCount,
        likedByMe = likedByMe,
        distanceKm = distanceKm,
        isFeatured = featured,
        verification = verificationLevel.toVerificationLevel(verified)
    )
}

/** The feed shows one reel per listing, using its first video; listings without video are skipped. */
fun ListingFeedItemDto.toReel(): PropertyReel? {
    val video = videos.minByOrNull { it.displayOrder } ?: return null
    return PropertyReel(
        id = video.id,
        propertyId = id,
        videoUrl = video.videoUrl,
        thumbnailUrl = video.thumbnailUrl,
        durationSeconds = video.durationSeconds ?: 0,
        isLocked = locked,
        title = title,
        neighbourhood = neighbourhood,
        price = priceAmount?.let { Money(it, priceCurrency ?: "KES") },
        listingType = purpose.toListingType(),
        propertyType = propertyType.toPropertyType(),
        bedrooms = bedrooms,
        bathrooms = bathrooms,
        likeCount = likeCount,
        likedByMe = likedByMe,
        commentCount = commentCount,
        nearby = amenities.map { it.toDomain() }.sortedBy { it.distanceMeters ?: Int.MAX_VALUE },
        environment = environmentProfile?.toDomain(),
        distanceKm = distanceKm,
        isFeatured = featured,
        verification = verificationLevel.toVerificationLevel(verified)
    )
}

/** A verified listing with an unknown (newer) level still shows as verified. */
fun String?.toVerificationLevel(verified: Boolean): VerificationLevel? =
    if (!verified) null
    else VerificationLevel.entries.firstOrNull { it.name == this } ?: VerificationLevel.DOCUMENTS_CHECKED

// Unknown values from a newer backend shouldn't crash the app.
private fun String?.toListingType(): ListingType? =
    this?.removePrefix("FOR_")?.let { name -> ListingType.entries.firstOrNull { it.name == name } }

private fun String?.toPropertyType(): PropertyType? =
    this?.let { name -> PropertyType.entries.firstOrNull { it.name == name } }

fun ListingVideoDto.toDomain(): PropertyMedia.Video {
    return PropertyMedia.Video(
        url = videoUrl,
        thumbnailUrl = thumbnailUrl,
        durationSeconds = durationSeconds
    )
}

fun ListingAmenityDto.toDomain(): Amenity {
    return Amenity(
        id = id,
        name = name ?: type,
        category = AmenityCategory.entries.firstOrNull { it.name == category } ?: AmenityCategory.OTHER,
        distanceMeters = distanceKm?.multiply(BigDecimal(1000))?.toInt(),
        walkingMinutes = walkingMinutes
    )
}

fun EnvironmentProfileDto.toDomain(): EnvironmentScore {
    return EnvironmentScore(
        overall = null, // The backend doesn't compute an overall score
        noise = noiseLevel?.let { FactorScore(it, it.toRiskLevel()) },
        floodRisk = floodRiskLevel?.let { FactorScore(it, it.toRiskLevel()) },
        security = securityLevel?.let { FactorScore(it, it.toQualityRiskLevel()) },
        utilities = waterReliability?.let { FactorScore(it, it.toQualityRiskLevel()) },
        roadAccess = roadAccessQuality?.let { FactorScore(it, it.toQualityRiskLevel()) },
        power = powerReliability?.let { FactorScore(it, it.toQualityRiskLevel()) }
    )
}

private fun Int.toRiskLevel(): RiskLevel = when (this) {
    1, 2 -> RiskLevel.LOW
    3 -> RiskLevel.MEDIUM
    4, 5 -> RiskLevel.HIGH
    else -> RiskLevel.UNKNOWN
}

private fun Int.toQualityRiskLevel(): RiskLevel = when (this) {
    1, 2 -> RiskLevel.HIGH
    3 -> RiskLevel.MEDIUM
    4, 5 -> RiskLevel.LOW
    else -> RiskLevel.UNKNOWN
}

fun <T, R> PageDto<T>.toDomain(mapper: (T) -> R): PagedResult<R> {
    return PagedResult(
        data = items.map(mapper),
        // The backend pages by number; the next page number is the cursor.
        nextCursor = if (hasMore) (pageNumber + 1).toString() else null,
        hasMore = hasMore
    )
}

fun CommentDto.toDomain(): ListingComment = ListingComment(
    id = id,
    authorId = authorId,
    authorName = authorName,
    authorAvatarUrl = authorAvatarUrl,
    body = body,
    createdAt = createdAt,
    parentId = parentCommentId,
    isDeleted = deleted
)
