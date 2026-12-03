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
    val isPostingComment: Boolean = false,
    /** The question being answered, when replying. */
    val replyingTo: ListingComment? = null,
    /** Bumped after a successful post so the input clears. */
    val postedCount: Int = 0,
    /** An admin feature/unfeature call is in flight. */
    val isUpdatingFeature: Boolean = false,
    /** One-off message for a snackbar, cleared once shown. */
    val message: String? = null
)
