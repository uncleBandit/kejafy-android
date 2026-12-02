package com.pitahmzalendo.kejafy.feature.reels.presentation

import com.pitahmzalendo.kejafy.feature.listings.domain.model.ListingType
import com.pitahmzalendo.kejafy.feature.listings.domain.model.PropertyReel

enum class FeedFilter(val label: String, val listingType: ListingType?) {
    ForYou("For you", null),
    Rent("Rent", ListingType.RENT),
    Buy("Buy", ListingType.SALE)
}

data class ReelFeedUiState(
    val filter: FeedFilter = FeedFilter.ForYou,
    val reels: List<PropertyReel> = emptyList(),
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val error: String? = null,
    val nextCursor: String? = null,
    val hasMore: Boolean = false,
    val message: String? = null
)
