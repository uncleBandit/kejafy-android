package com.pitahmzalendo.kejafy.feature.map.presentation

import com.pitahmzalendo.kejafy.feature.listings.domain.model.PropertyListing

data class MapPoint(val latitude: Double, val longitude: Double)

data class MapUiState(
    val results: List<PropertyListing> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    /** Centre and radius of the last search, drawn as a circle. */
    val searchedCenter: MapPoint? = null,
    val searchedRadiusKm: Double = 15.0,
    val userLocation: MapPoint? = null,
    val isLocating: Boolean = false,
    val message: String? = null
) {
    /** Locked listings come without coordinates, so only these get pins. */
    val pinned get() = results.filter { !it.isLocked && (it.location.latitude != 0.0 || it.location.longitude != 0.0) }
    val lockedCount get() = results.count { it.isLocked }
}
