package com.pitahmzalendo.kejafy.feature.listings.domain.model

/**
 * One listing in the vertical video feed, shown through its first video.
 *
 * When [isLocked] is true (guests and non-subscribers), the backend withholds
 * title, price, type and location, so those fields are null — never filled
 * with placeholders. Likes, comments, nearby amenities and environment
 * scores are always present.
 */
data class PropertyReel(
    val id: Long,
    val propertyId: Long,
    val videoUrl: String,
    val thumbnailUrl: String?,
    val durationSeconds: Int,
    val isLocked: Boolean,
    val title: String?,
    val neighbourhood: String?,
    val price: Money?,
    val listingType: ListingType?,
    val propertyType: PropertyType?,
    val bedrooms: Int?,
    val bathrooms: Int?,
    val likeCount: Long,
    val likedByMe: Boolean,
    val commentCount: Long,
    val nearby: List<Amenity>,
    val environment: EnvironmentScore?,
    val distanceKm: Double?,
    val isFeatured: Boolean = false,
    val verification: VerificationLevel? = null
)
