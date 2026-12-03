package com.pitahmzalendo.kejafy.feature.agent.presentation

import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pitahmzalendo.kejafy.core.location.LocationTracker
import com.pitahmzalendo.kejafy.core.network.httpCode
import com.pitahmzalendo.kejafy.core.network.userMessage
import com.pitahmzalendo.kejafy.feature.agent.data.MediaTools
import com.pitahmzalendo.kejafy.feature.agent.domain.model.AgentListing
import com.pitahmzalendo.kejafy.feature.agent.domain.model.EnvironmentRatings
import com.pitahmzalendo.kejafy.feature.agent.domain.model.ListingFields
import com.pitahmzalendo.kejafy.feature.agent.domain.model.ListingStatus
import com.pitahmzalendo.kejafy.feature.agent.domain.model.NearbyPlaceType
import com.pitahmzalendo.kejafy.feature.agent.domain.model.UploadPurpose
import com.pitahmzalendo.kejafy.feature.agent.domain.repository.AgentRepository
import com.pitahmzalendo.kejafy.feature.listings.domain.model.ListingType
import com.pitahmzalendo.kejafy.feature.listings.domain.model.PropertyType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class EditorStep(val title: String) {
    Details("Details"),
    Location("Location"),
    Videos("Video tour"),
    Area("Neighbourhood"),
    Review("Review")
}

data class UploadProgress(val label: String, val fraction: Float?)

data class ListingEditorUiState(
    val isLoading: Boolean = false,
    val step: EditorStep = EditorStep.Details,
    /** The saved copy from the server; null until the first save. */
    val listing: AgentListing? = null,
    val title: String = "",
    val description: String = "",
    val listingType: ListingType = ListingType.RENT,
    val propertyType: PropertyType? = null,
    val price: String = "",
    val bedrooms: Int? = null,
    val bathrooms: Int? = null,
    val neighbourhood: String = "",
    val latitude: Double? = null,
    val longitude: Double? = null,
    val isLocating: Boolean = false,
    val ratings: EnvironmentRatings = EnvironmentRatings(),
    val isSaving: Boolean = false,
    val upload: UploadProgress? = null,
    val message: String? = null,
    /** Set when submitting hit the seller plan's active-listing limit (HTTP 402); the screen offers an upgrade. */
    val limitReached: String? = null,
    /** Set after submit/archive; the screen closes. */
    val done: Boolean = false
) {
    val isEditable get() = listing == null || listing.status.isEditable

    val detailsError: String?
        get() = when {
            title.trim().length < 8 -> "Give it a clear title (at least 8 characters)."
            description.trim().length < 30 -> "Describe the home in a few sentences (at least 30 characters)."
            propertyType == null -> "Choose the property type."
            (price.toLongOrNull() ?: 0) <= 0 -> "Enter the price."
            else -> null
        }

    val locationError: String?
        get() = when {
            neighbourhood.isBlank() -> "Enter the neighbourhood or estate."
            latitude == null || longitude == null -> "Pin the exact location."
            else -> null
        }
}

class ListingEditorViewModel(
    private val repository: AgentRepository,
    private val mediaTools: MediaTools,
    private val locationTracker: LocationTracker
) : ViewModel() {

    private val _uiState = MutableStateFlow(ListingEditorUiState())
    val uiState: StateFlow<ListingEditorUiState> = _uiState.asStateFlow()

    private var loadedId: Long? = null

    /** [id] 0 starts a new listing. */
    fun start(id: Long) {
        if (loadedId == id) return
        loadedId = id
        if (id == 0L) {
            _uiState.value = ListingEditorUiState()
            return
        }
        _uiState.value = ListingEditorUiState(isLoading = true)
        viewModelScope.launch {
            repository.getListing(id)
                .onSuccess { listing ->
                    _uiState.value = fromListing(listing).copy(
                        // Something to fix → land on the overview with the reason; otherwise start at the top.
                        step = if (listing.status.isEditable && listing.status != ListingStatus.REJECTED) EditorStep.Details else EditorStep.Review
                    )
                }
                .onFailure { e -> _uiState.update { it.copy(isLoading = false, message = e.userMessage("Couldn't load the listing.")) } }
        }
    }

    /** Forget the current listing so the next open starts fresh. */
    fun reset() {
        loadedId = null
        _uiState.value = ListingEditorUiState()
    }

    fun edit(transform: (ListingEditorUiState) -> ListingEditorUiState) = _uiState.update(transform)

    fun goTo(step: EditorStep) {
        // Media, area and review need a saved listing to attach to.
        if (step.ordinal > EditorStep.Location.ordinal && _uiState.value.listing == null) return
        _uiState.update { it.copy(step = step) }
    }

    fun back(): Boolean {
        val step = _uiState.value.step
        if (step == EditorStep.Details) return false
        _uiState.update { it.copy(step = EditorStep.entries[step.ordinal - 1]) }
        return true
    }

    fun next() {
        val state = _uiState.value
        if (state.isSaving || state.upload != null) return
        if (!state.isEditable) {
            if (state.step != EditorStep.Review) _uiState.update { it.copy(step = EditorStep.entries[state.step.ordinal + 1]) }
            return
        }
        when (state.step) {
            EditorStep.Details -> state.detailsError?.let(::showMessage) ?: _uiState.update { it.copy(step = EditorStep.Location) }
            EditorStep.Location -> state.locationError?.let(::showMessage) ?: saveFields()
            EditorStep.Videos -> if (state.listing?.videos.isNullOrEmpty()) showMessage("Add at least one video tour.")
                                 else _uiState.update { it.copy(step = EditorStep.Area) }
            EditorStep.Area -> saveRatings()
            EditorStep.Review -> submit()
        }
    }

    fun useCurrentLocation() {
        _uiState.update { it.copy(isLocating = true) }
        viewModelScope.launch {
            val location = locationTracker.getCurrentLocation()
            _uiState.update {
                if (location == null) it.copy(isLocating = false, message = "Couldn't get your location. Turn on location and try again.")
                else it.copy(isLocating = false, latitude = location.latitude, longitude = location.longitude)
            }
        }
    }

    private fun saveFields() {
        val state = _uiState.value
        val fields = ListingFields(
            title = state.title,
            description = state.description,
            propertyType = state.propertyType ?: return,
            listingType = state.listingType,
            price = state.price.toLongOrNull() ?: return,
            bedrooms = state.bedrooms,
            bathrooms = state.bathrooms,
            neighbourhood = state.neighbourhood,
            latitude = state.latitude ?: return,
            longitude = state.longitude ?: return
        )
        _uiState.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            val existing = state.listing
            val result = if (existing == null) repository.createListing(fields) else repository.updateListing(existing.id, fields)
            result
                .onSuccess { saved -> _uiState.update { it.copy(isSaving = false, listing = saved, step = EditorStep.Videos) } }
                .onFailure { e -> _uiState.update { it.copy(isSaving = false, message = e.userMessage("Couldn't save the listing.")) } }
        }
    }

    fun addVideo(uri: Uri) {
        val listing = _uiState.value.listing ?: return
        if (_uiState.value.upload != null) return
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(upload = UploadProgress("Preparing video…", null)) }
                val info = mediaTools.inspectVideo(uri)
                val thumbnailUrl = info.thumbnailJpeg?.let { jpeg ->
                    _uiState.update { it.copy(upload = UploadProgress("Uploading cover…", null)) }
                    repository.upload(UploadPurpose.LISTING_PHOTO, jpeg, "image/jpeg").getOrThrow()
                }
                val videoUrl = repository.upload(UploadPurpose.LISTING_VIDEO, uri) { fraction ->
                    _uiState.update { it.copy(upload = UploadProgress("Uploading video…", fraction)) }
                }.getOrThrow()
                _uiState.update { it.copy(upload = UploadProgress("Saving…", null)) }
                val saved = repository.addVideo(listing.id, videoUrl, thumbnailUrl, info.durationSeconds).getOrThrow()
                _uiState.update { it.copy(upload = null, listing = saved) }
            } catch (e: Exception) {
                Log.w(TAG, "Video upload failed", e)
                _uiState.update { it.copy(upload = null, message = e.userMessage("The video didn't upload. Please try again.")) }
            }
        }
    }

    fun addNearbyPlace(type: NearbyPlaceType, name: String, distanceKm: Double, walkingMinutes: Int?) {
        val listing = _uiState.value.listing ?: return
        _uiState.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            repository.addNearbyPlace(listing.id, type, name.trim(), distanceKm, walkingMinutes)
                .onSuccess { saved -> _uiState.update { it.copy(isSaving = false, listing = saved) } }
                .onFailure { e -> _uiState.update { it.copy(isSaving = false, message = e.userMessage("Couldn't add the place.")) } }
        }
    }

    fun removeNearbyPlace(amenityId: Long) {
        val listing = _uiState.value.listing ?: return
        viewModelScope.launch {
            repository.removeNearbyPlace(listing.id, amenityId)
                .onSuccess { saved -> _uiState.update { it.copy(listing = saved) } }
                .onFailure { e -> showMessage(e.userMessage("Couldn't remove the place.")) }
        }
    }

    private fun saveRatings() {
        val state = _uiState.value
        val listing = state.listing ?: return
        if (state.ratings == listing.environment) {
            _uiState.update { it.copy(step = EditorStep.Review) }
            return
        }
        _uiState.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            repository.updateEnvironment(listing.id, state.ratings)
                .onSuccess { saved -> _uiState.update { it.copy(isSaving = false, listing = saved, step = EditorStep.Review) } }
                .onFailure { e -> _uiState.update { it.copy(isSaving = false, message = e.userMessage("Couldn't save the area ratings.")) } }
        }
    }

    private fun submit() {
        val listing = _uiState.value.listing ?: return
        _uiState.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            repository.submit(listing.id)
                .onSuccess { _uiState.update { it.copy(isSaving = false, done = true, message = "Sent for review. We'll publish it once approved.") } }
                .onFailure { e ->
                    _uiState.update {
                        if (e.httpCode == 402) it.copy(isSaving = false, limitReached = e.userMessage("You've reached your plan's listing limit."))
                        else it.copy(isSaving = false, message = e.userMessage("Couldn't submit the listing."))
                    }
                }
        }
    }

    fun dismissLimitReached() = _uiState.update { it.copy(limitReached = null) }

    fun archive() {
        val listing = _uiState.value.listing ?: return
        _uiState.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            repository.archive(listing.id)
                .onSuccess { _uiState.update { it.copy(isSaving = false, done = true, message = "Listing archived.") } }
                .onFailure { e -> _uiState.update { it.copy(isSaving = false, message = e.userMessage("Couldn't archive the listing.")) } }
        }
    }

    fun newCaptureUri(): Uri = mediaTools.newCaptureUri("mp4")

    fun showMessage(message: String) = _uiState.update { it.copy(message = message) }

    fun messageShown() = _uiState.update { it.copy(message = null) }

    private fun fromListing(listing: AgentListing) = ListingEditorUiState(
        listing = listing,
        title = listing.title,
        description = listing.description,
        listingType = listing.listingType,
        propertyType = listing.propertyType,
        price = listing.price.amount.toBigInteger().toString(),
        bedrooms = listing.bedrooms,
        bathrooms = listing.bathrooms,
        neighbourhood = listing.neighbourhood,
        latitude = listing.latitude,
        longitude = listing.longitude,
        ratings = listing.environment
    )

    private companion object {
        const val TAG = "ListingEditorVM"
    }
}
