package com.pitahmzalendo.kejafy.feature.reels.presentation

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pitahmzalendo.kejafy.feature.listings.domain.usecase.GetReelFeedUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ReelFeedViewModel(
    private val getReelFeedUseCase: GetReelFeedUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReelFeedUiState())
    val uiState: StateFlow<ReelFeedUiState> = _uiState.asStateFlow()

    init {
        loadFeed()
    }

    private var loadJob: Job? = null

    fun setFilter(filter: FeedFilter) {
        if (filter == _uiState.value.filter) return
        _uiState.update { it.copy(filter = filter, reels = emptyList(), nextCursor = null, hasMore = false) }
        loadFeed()
    }

    fun loadFeed() {
        val filter = _uiState.value.filter
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            getReelFeedUseCase(listingType = filter.listingType)
                .onSuccess { page ->
                    _uiState.update {
                        it.copy(reels = page.data, nextCursor = page.nextCursor, hasMore = page.hasMore, isLoading = false)
                    }
                }
                .onFailure { error ->
                    Log.w(TAG, "Couldn't load the feed", error)
                    _uiState.update {
                        it.copy(error = "We couldn't load listings. Check your connection and try again.", isLoading = false)
                    }
                }
        }
    }

    /** Called as the user nears the end of what's loaded. */
    fun loadMore() {
        val state = _uiState.value
        if (!state.hasMore || state.isLoading || state.isLoadingMore) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingMore = true) }
            getReelFeedUseCase(state.nextCursor, state.filter.listingType)
                .onSuccess { page ->
                    _uiState.update {
                        it.copy(
                            reels = it.reels + page.data,
                            nextCursor = page.nextCursor,
                            hasMore = page.hasMore,
                            isLoadingMore = false
                        )
                    }
                }
                .onFailure { error ->
                    // Keep what's shown; the next scroll near the end retries.
                    Log.w(TAG, "Couldn't load more of the feed", error)
                    _uiState.update { it.copy(isLoadingMore = false) }
                }
        }
    }

    private companion object {
        const val TAG = "ReelFeedViewModel"
    }
}
