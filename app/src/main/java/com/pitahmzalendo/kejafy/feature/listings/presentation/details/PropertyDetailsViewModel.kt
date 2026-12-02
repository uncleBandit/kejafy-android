package com.pitahmzalendo.kejafy.feature.listings.presentation.details

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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
    private val startConversationUseCase: StartConversationUseCase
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
                    val message = if (error is HttpException && error.code() == 403) {
                        "Chatting with agents needs an active subscription."
                    } else {
                        "Couldn't start the chat. Please try again."
                    }
                    _uiState.update { it.copy(isStartingChat = false, message = message) }
                }
        }
    }

    fun showMessage(message: String) = _uiState.update { it.copy(message = message) }

    fun messageShown() = _uiState.update { it.copy(message = null) }

    private companion object {
        const val TAG = "PropertyDetailsVM"
    }
}
