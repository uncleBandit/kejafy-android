package com.pitahmzalendo.kejafy.feature.listings.data.remote.dto

import java.math.BigDecimal

data class ListingAmenityDto(
    val id: Long,
    val type: String,
    val category: String,
    val name: String?,
    val distanceKm: BigDecimal?,
    val walkingMinutes: Int?,
    val source: String?
)
