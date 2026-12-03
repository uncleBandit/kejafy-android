package com.pitahmzalendo.kejafy.feature.listings.presentation.details

import com.pitahmzalendo.kejafy.feature.admin.domain.AdminRepository
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pitahmzalendo.kejafy.core.network.userMessage
import com.pitahmzalendo.kejafy.feature.listings.domain.model.ListingComment
import com.pitahmzalendo.kejafy.feature.listings.domain.model.ReportReason
import com.pitahmzalendo.kejafy.feature.listings.domain.repository.ListingRepository
import com.pitahmzalendo.kejafy.feature.listings.domain.usecase.GetListingCommentsUseCase
import com.pitahmzalendo.kejafy.feature.listings.domain.usecase.GetListingUseCase
import com.pitahmzalendo.kejafy.feature.messaging.domain.usecase.StartConversationUseCase
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException

class PropertyDetailsViewModel(
    private val getListingUseCase: GetListingUseCase,
    private val getListingCommentsUseCase: GetListingCommentsUseCase,
    private val startConversationUseCase: StartConversationUseCase,
    private val listingRepository: ListingRepository,
    private val adminRepository: AdminRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PropertyDetailsUiState())
    val uiState: StateFlow<PropertyDetailsUiState> = _uiState.asStateFlow()

    private val _openConversation = MutableSharedFlow<Long>()
    /** Emits a conversation id to navigate to once a chat has been started. */
    val openConversation: SharedFlow<Long> = _openConversation.asSharedFlow()

    private var loadedId: Long? = null

    fun loadListing(id: Long, force: Boolean = false) {
        if (!force && loadedId == id && _uiState.value.listing != null) return
        loadedId = id
        viewModelScope.launch {
            _uiState.value = PropertyDetailsUiState(isLoading = true)
            val comments = async { getListingCommentsUseCase(id) }
            getListingUseCase(id)
                .onSuccess { listing -> _uiState.update { it.copy(isLoading = false, listing = listing) } }
                .onFailure { error ->
                    Log.w(TAG, "Couldn't load listing $id", error)
                    val message = if (error is HttpException && error.code() == 404) {
                        "This listing is no longer available."
                    } else {
                        "We couldn't load this listing. Check your connection and try again."
                    }
                    _uiState.update { it.copy(isLoading = false, error = message) }
                }
            comments.await()
                .onSuccess { list -> _uiState.update { it.copy(comments = list) } }
                .onFailure { error ->
                    val needsSignIn = error is HttpException && error.code() == 401
                    if (!needsSignIn) Log.w(TAG, "Couldn't load comments for $id", error)
                    _uiState.update { it.copy(commentsNeedSignIn = needsSignIn) }
                }
        }
    }

    fun startChat() {
        val listing = _uiState.value.listing ?: return
        if (_uiState.value.isStartingChat) return
        viewModelScope.launch {
            _uiState.update { it.copy(isStartingChat = true) }
            startConversationUseCase(listing.id)
                .onSuccess { conversation ->
                    _uiState.update { it.copy(isStartingChat = false) }
                    _openConversation.emit(conversation.id)
                }
                .onFailure { error ->
                    Log.w(TAG, "Couldn't start chat for ${listing.id}", error)
                    val message = error.userMessage("Couldn't start the chat. Please try again.")
                    _uiState.update { it.copy(isStartingChat = false, message = message) }
                }
        }
    }

    /** Admin only: feature the listing for free for [days], or stop featuring it when null. */
    fun setFeatured(days: Int?) {
        val listing = _uiState.value.listing ?: return
        if (_uiState.value.isUpdatingFeature) return
        _uiState.update { it.copy(isUpdatingFeature = true) }
        viewModelScope.launch {
            val result = if (days == null) adminRepository.unfeatureListing(listing.id) else adminRepository.featureListing(listing.id, days)
            result
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isUpdatingFeature = false,
                            listing = it.listing?.copy(isFeatured = days != null),
                            message = if (days == null) "No longer featured." else "Featured for $days more ${if (days == 1) "day" else "days"}."
                        )
                    }
                }
                .onFailure { e -> _uiState.update { it.copy(isUpdatingFeature = false, message = e.userMessage("Couldn't update featuring.")) } }
        }
    }

    fun toggleLike() {
        val listing = _uiState.value.listing ?: return
        val liked = !listing.likedByMe
        _uiState.update { it.copy(listing = listing.copy(likedByMe = liked, likeCount = (listing.likeCount + if (liked) 1 else -1).coerceAtLeast(0))) }
        viewModelScope.launch {
            listingRepository.setLiked(listing.id, liked).onFailure { e ->
                _uiState.update { it.copy(listing = listing, message = e.userMessage("Couldn't update your like.")) }
            }
        }
    }

    fun replyTo(comment: ListingComment?) = _uiState.update { it.copy(replyingTo = comment) }

    fun postComment(body: String) {
        val listing = _uiState.value.listing ?: return
        if (body.isBlank() || _uiState.value.isPostingComment) return
        val parent = _uiState.value.replyingTo
        _uiState.update { it.copy(isPostingComment = true) }
        viewModelScope.launch {
            listingRepository.postComment(listing.id, body, parent?.id)
                .onSuccess { comment ->
                    _uiState.update {
                        it.copy(
                            isPostingComment = false,
                            replyingTo = null,
                            postedCount = it.postedCount + 1,
                            comments = it.comments + comment,
                            listing = it.listing?.let { l -> l.copy(commentCount = l.commentCount + 1) }
                        )
                    }
                }
                .onFailure { e ->
                    val message = e.userMessage("Couldn't post that. Please try again.")
                    _uiState.update { it.copy(isPostingComment = false, message = message) }
                }
        }
    }

    fun deleteComment(comment: ListingComment) {
        val listing = _uiState.value.listing ?: return
        viewModelScope.launch {
            listingRepository.deleteComment(listing.id, comment.id)
                .onSuccess {
                    _uiState.update { s ->
                        // Replies go with their question: they'd have nothing to hang under.
                        val removed = s.comments.filter { it.id == comment.id || it.parentId == comment.id }
                        s.copy(
                            comments = s.comments - removed.toSet(),
                            replyingTo = s.replyingTo?.takeUnless { r -> removed.any { it.id == r.id } },
                            listing = s.listing?.let { l -> l.copy(commentCount = (l.commentCount - 1).coerceAtLeast(0)) },
                            message = "Comment deleted."
                        )
                    }
                }
                .onFailure { e -> showMessage(e.userMessage("Couldn't delete that comment.")) }
        }
    }

    fun report(reason: ReportReason, details: String?) {
        val listing = _uiState.value.listing ?: return
        viewModelScope.launch {
            listingRepository.reportListing(listing.id, reason, details)
                .onSuccess { showMessage("Thanks. Our team will look into it.") }
                .onFailure { e -> showMessage(e.userMessage("Couldn't send the report.")) }
        }
    }

    fun showMessage(message: String) = _uiState.update { it.copy(message = message) }

    fun messageShown() = _uiState.update { it.copy(message = null) }

    private companion object {
        const val TAG = "PropertyDetailsVM"
    }
}
