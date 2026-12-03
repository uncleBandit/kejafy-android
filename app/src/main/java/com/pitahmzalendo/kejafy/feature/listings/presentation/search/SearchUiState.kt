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
    val hasMore: Boolean = false,
    /** Paid promotions running now, shown as a strip while browsing. */
    val featured: List<PropertyListing> = emptyList(),
    /** The current query and filters came from the user's home preferences, untouched since. */
    val fromPreferences: Boolean = false
) {
    /** Plain browsing (no search of their own), so the featured strip fits. */
    val isBrowsing: Boolean
        get() = fromPreferences || (query.isBlank() && filters == ListingFilters())

    /** Filters set in the sheet, for the badge on the filter button. */
    val activeFilterCount: Int
        get() = listOfNotNull(
            filters.minPrice, filters.maxPrice, filters.bedrooms, filters.bathrooms,
            filters.sort.takeIf { it != com.pitahmzalendo.kejafy.feature.listings.domain.model.ListingSort.NEWEST }
        ).size
}
