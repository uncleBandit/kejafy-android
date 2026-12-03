package com.pitahmzalendo.kejafy.feature.listings.data.remote.dto

import java.math.BigDecimal

data class ListingFeedItemDto(
    val id: Long,
    val locked: Boolean,
    val videos: List<ListingVideoDto>,
    val likeCount: Long,
    val likedByMe: Boolean,
    val commentCount: Long,
    val amenities: List<ListingAmenityDto>,
    val environmentProfile: EnvironmentProfileDto?,
    val title: String?,
    val description: String?,
    val propertyType: String?,
    val purpose: String?,
    val priceAmount: BigDecimal?,
    val priceCurrency: String?,
    val bedrooms: Int?,
    val bathrooms: Int?,
    val neighbourhood: String?,
    val latitude: Double?,
    val longitude: Double?,
    val distanceKm: Double?,
    /** Paid promotion running now; the feed lists these first. */
    val featured: Boolean = false,
    /** Checked by the KejaFy team; earned, never bought. */
    val verified: Boolean = false,
    val verificationLevel: String? = null,
    /** On every card, so a guest can open the seller's profile too. */
    val sellerId: Long? = null,
    /** Signed-in only. */
    val sellerName: String? = null,
    val sellerAvatarUrl: String? = null
)
