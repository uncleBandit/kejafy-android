package com.pitahmzalendo.kejafy.feature.listings.domain.model

data class PropertyListing(
    val id: Long,
    val title: String,
    val description: String?,
    val listingType: ListingType,
    val propertyType: PropertyType,
    val price: Money,
    val location: PropertyLocation,
    val bedrooms: Int?,
    val bathrooms: Int?,
    val amenities: List<Amenity>,
    val media: List<PropertyMedia>,
    val environmentScore: EnvironmentScore?,
    val agent: AgentSummary?,
    /** Guests and non-subscribers: title, price, type and location are withheld by the backend. */
    val isLocked: Boolean = false,
    val likeCount: Long = 0,
    val commentCount: Long = 0,
    val likedByMe: Boolean = false,
    /** Straight-line distance from the search centre, for geo searches only. */
    val distanceKm: Double? = null
)
