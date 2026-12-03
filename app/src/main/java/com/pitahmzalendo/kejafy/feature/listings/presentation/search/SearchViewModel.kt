package com.pitahmzalendo.kejafy.feature.listings.presentation.search

import com.pitahmzalendo.kejafy.feature.profile.domain.HomePreferences
import com.pitahmzalendo.kejafy.feature.profile.domain.AccountRepository
import com.pitahmzalendo.kejafy.feature.listings.domain.repository.ListingRepository
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pitahmzalendo.kejafy.core.network.userMessage
import com.pitahmzalendo.kejafy.feature.listings.domain.model.ListingFilters
import com.pitahmzalendo.kejafy.feature.listings.domain.usecase.SearchListingsUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SearchViewModel(
    private val searchListingsUseCase: SearchListingsUseCase,
    private val listingRepository: ListingRepository,
    private val accountRepository: AccountRepository,
    private val isSignedIn: () -> Boolean
) : ViewModel() {

    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null
    private var started = false

    /** Shows the newest listings the first time Explore opens. */
    fun start() {
        if (started) return
        started = true
        loadFeatured()
        if (!isSignedIn()) {
            search(debounce = false)
            return
        }
        viewModelScope.launch {
            // Start from what the user said they want; fall back to newest if it can't load.
            accountRepository.getHomePreferences().getOrNull()
                ?.takeIf { it.saved && !it.isEmpty }
                ?.let(::setPreferences)
            search(debounce = false)
        }
    }

    /** Switches Explore to [preferences], e.g. right after they're edited. */
    fun applyPreferences(preferences: HomePreferences) {
        setPreferences(preferences)
        if (started) search(debounce = false)
    }

    private fun setPreferences(preferences: HomePreferences) = _uiState.update {
        it.copy(
            filters = preferences.toFilters(),
            query = preferences.neighbourhood.orEmpty(),
            fromPreferences = !preferences.isEmpty
        )
    }

    private fun loadFeatured() {
        viewModelScope.launch {
            // A missing strip isn't worth an error; search still works.
            listingRepository.getFeaturedListings().onSuccess { list -> _uiState.update { it.copy(featured = list) } }
        }
    }

    fun onQueryChange(query: String) {
        _uiState.update { it.copy(query = query, fromPreferences = false) }
        search(debounce = true)
    }

    fun onFiltersChange(filters: ListingFilters) {
        _uiState.update { it.copy(filters = filters, fromPreferences = false) }
        search(debounce = false)
    }

    fun retry() {
        search(debounce = false)
        if (_uiState.value.featured.isEmpty()) loadFeatured()
    }

    private fun search(debounce: Boolean) {
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            if (debounce) delay(350)
            _uiState.update { it.copy(isLoading = true, error = null) }
            val state = _uiState.value
            searchListingsUseCase(state.filters.copy(neighbourhood = state.query.trim().ifBlank { null }))
                .onSuccess { page ->
                    _uiState.update {
                        it.copy(results = page.data, nextCursor = page.nextCursor, hasMore = page.hasMore, isLoading = false)
                    }
                }
                .onFailure { e -> _uiState.update { it.copy(error = e.userMessage("Search didn't work. Please try again."), isLoading = false) } }
        }
    }

    fun loadMore() {
        val state = _uiState.value
        if (!state.hasMore || state.isLoading || state.isLoadingMore) return
        _uiState.update { it.copy(isLoadingMore = true) }
        viewModelScope.launch {
            searchListingsUseCase(state.filters.copy(neighbourhood = state.query.trim().ifBlank { null }), state.nextCursor)
                .onSuccess { page ->
                    _uiState.update {
                        it.copy(results = it.results + page.data, nextCursor = page.nextCursor, hasMore = page.hasMore, isLoadingMore = false)
                    }
                }
                .onFailure { _uiState.update { it.copy(isLoadingMore = false) } }
        }
    }
}
