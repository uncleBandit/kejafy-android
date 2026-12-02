package com.pitahmzalendo.kejafy.feature.listings.presentation.search

import com.pitahmzalendo.kejafy.feature.listings.domain.model.ListingFilters
import com.pitahmzalendo.kejafy.feature.listings.domain.model.PropertyListing

data class SearchUiState(
    val query: String = "",
    val filters: ListingFilters = ListingFilters(),
    val results: List<PropertyListing> = emptyList(),
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val error: String? = null,
    val nextCursor: String? = null,
    val hasMore: Boolean = false
) {
    /** Filters set in the sheet, for the badge on the filter button. */
    val activeFilterCount: Int
        get() = listOfNotNull(
            filters.minPrice, filters.maxPrice, filters.bedrooms, filters.bathrooms,
            filters.sort.takeIf { it != com.pitahmzalendo.kejafy.feature.listings.domain.model.ListingSort.NEWEST }
        ).size
}
