package com.pitahmzalendo.kejafy.feature.listings.presentation.seller

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pitahmzalendo.kejafy.core.network.httpCode
import com.pitahmzalendo.kejafy.core.network.userMessage
import com.pitahmzalendo.kejafy.feature.listings.domain.model.PropertyListing
import com.pitahmzalendo.kejafy.feature.listings.domain.model.ReportReason
import com.pitahmzalendo.kejafy.feature.listings.domain.model.SellerProfile
import com.pitahmzalendo.kejafy.feature.listings.domain.repository.ListingRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SellerProfileUiState(
    val isLoading: Boolean = true,
    val error: String? = null,
    /** The seller doesn't exist, doesn't sell, or is suspended. */
    val notFound: Boolean = false,
    val profile: SellerProfile? = null,
    val listings: List<PropertyListing> = emptyList(),
    val isLoadingMore: Boolean = false,
    val nextCursor: String? = null,
    val message: String? = null
)

/** A seller's public profile and their live listings. */
class SellerProfileViewModel(private val listingRepository: ListingRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(SellerProfileUiState())
    val uiState: StateFlow<SellerProfileUiState> = _uiState.asStateFlow()

    private var sellerId = 0L
    private var loadJob: Job? = null

    /** Opens [id]'s profile; [force] reloads, e.g. after signing in unlocks it. */
    fun start(id: Long, force: Boolean = false) {
        if (id == sellerId && !force && _uiState.value.error == null && !_uiState.value.isLoading) return
        if (id != sellerId) _uiState.value = SellerProfileUiState()
        sellerId = id
        load()
    }

    fun load() {
        loadJob?.cancel()
        _uiState.update { it.copy(isLoading = it.profile == null, error = null, notFound = false) }
        loadJob = viewModelScope.launch {
            val profile = listingRepository.getSeller(sellerId)
            val listings = listingRepository.getSellerListings(sellerId, cursor = null)
            profile
                .onSuccess { p ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            profile = p,
                            listings = listings.getOrNull()?.data ?: it.listings,
                            nextCursor = listings.getOrNull()?.nextCursor,
                            message = listings.exceptionOrNull()?.userMessage("Couldn't load their listings.")
                        )
                    }
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(isLoading = false, notFound = e.httpCode == 404, error = e.userMessage("Couldn't load this seller."))
                    }
                }
        }
    }

    fun loadMore() {
        val state = _uiState.value
        val cursor = state.nextCursor ?: return
        if (state.isLoadingMore) return
        _uiState.update { it.copy(isLoadingMore = true) }
        viewModelScope.launch {
            listingRepository.getSellerListings(sellerId, cursor)
                .onSuccess { page ->
                    _uiState.update { s ->
                        val known = s.listings.map { it.id }.toSet()
                        s.copy(isLoadingMore = false, listings = s.listings + page.data.filterNot { it.id in known }, nextCursor = page.nextCursor)
                    }
                }
                .onFailure { e -> _uiState.update { it.copy(isLoadingMore = false, message = e.userMessage()) } }
        }
    }

    fun report(reason: ReportReason, details: String?) {
        viewModelScope.launch {
            listingRepository.reportAgent(sellerId, reason, details)
                .onSuccess { _uiState.update { it.copy(message = "Thanks. Our team will look into this seller.") } }
                .onFailure { e -> _uiState.update { it.copy(message = e.userMessage("Couldn't send the report.")) } }
        }
    }

    fun messageShown() = _uiState.update { it.copy(message = null) }
}
