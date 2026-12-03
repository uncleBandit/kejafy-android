package com.pitahmzalendo.kejafy.feature.map.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pitahmzalendo.kejafy.core.location.LocationTracker
import com.pitahmzalendo.kejafy.core.network.userMessage
import com.pitahmzalendo.kejafy.feature.listings.domain.model.ListingFilters
import com.pitahmzalendo.kejafy.feature.listings.domain.model.ListingSort
import com.pitahmzalendo.kejafy.feature.listings.domain.model.SearchLocation
import com.pitahmzalendo.kejafy.feature.listings.domain.usecase.SearchListingsUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MapViewModel(
    private val searchListingsUseCase: SearchListingsUseCase,
    private val locationTracker: LocationTracker
) : ViewModel() {

    private val _uiState = MutableStateFlow(MapUiState())
    val uiState: StateFlow<MapUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    /** First open: homes around central Nairobi. */
    fun start() {
        if (_uiState.value.searchedCenter == null) searchArea(NAIROBI, 15.0)
    }

    /** Runs the last search again, e.g. after signing in, when the results come back with pins. */
    fun refresh() {
        val center = _uiState.value.searchedCenter ?: return
        searchArea(center, _uiState.value.searchedRadiusKm)
    }

    /** Listings within [radiusKm] of [center], nearest first. The backend caps the radius at 100 km. */
    fun searchArea(center: MapPoint, radiusKm: Double) {
        val radius = radiusKm.coerceIn(1.0, 100.0)
        _uiState.update { it.copy(isLoading = true, error = null, searchedCenter = center, searchedRadiusKm = radius) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            val filters = ListingFilters(
                location = SearchLocation(center.latitude, center.longitude, radius),
                sort = ListingSort.DISTANCE
            )
            searchListingsUseCase(filters)
                .onSuccess { page -> _uiState.update { it.copy(isLoading = false, results = page.data) } }
                .onFailure { e -> _uiState.update { it.copy(isLoading = false, error = e.userMessage("Couldn't search this area.")) } }
        }
    }

    /** Finds the device, then searches around it. Calls [onFound] so the map can move there. */
    fun locateMe(onFound: (MapPoint) -> Unit) {
        _uiState.update { it.copy(isLocating = true) }
        viewModelScope.launch {
            val location = locationTracker.getCurrentLocation()
            if (location == null) {
                _uiState.update { it.copy(isLocating = false, message = "Couldn't find you. Turn on location and try again.") }
                return@launch
            }
            val point = MapPoint(location.latitude, location.longitude)
            _uiState.update { it.copy(isLocating = false, userLocation = point) }
            onFound(point)
            searchArea(point, 5.0)
        }
    }

    fun messageShown() = _uiState.update { it.copy(message = null) }

    companion object {
        val NAIROBI = MapPoint(-1.2921, 36.8219)
    }
}
