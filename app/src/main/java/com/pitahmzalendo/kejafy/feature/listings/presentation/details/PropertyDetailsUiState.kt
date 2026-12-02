package com.pitahmzalendo.kejafy.feature.listings.presentation.details

import com.pitahmzalendo.kejafy.feature.listings.domain.model.ListingComment
import com.pitahmzalendo.kejafy.feature.listings.domain.model.PropertyListing

data class PropertyDetailsUiState(
    val isLoading: Boolean = true,
    val listing: PropertyListing? = null,
    val error: String? = null,
    val comments: List<ListingComment> = emptyList(),
    /** The backend refused the comments (not signed in); shown as a prompt, not an error. */
    val commentsNeedSignIn: Boolean = false,
    val isStartingChat: Boolean = false,
    /** One-off message for a snackbar, cleared once shown. */
    val message: String? = null
)
