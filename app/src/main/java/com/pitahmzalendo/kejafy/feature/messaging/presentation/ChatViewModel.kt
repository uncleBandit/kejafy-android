package com.pitahmzalendo.kejafy.feature.messaging.presentation

import com.pitahmzalendo.kejafy.feature.listings.domain.model.ReportReason
import com.pitahmzalendo.kejafy.feature.listings.domain.repository.ListingRepository
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pitahmzalendo.kejafy.core.network.userMessage
import com.pitahmzalendo.kejafy.feature.messaging.domain.model.Message
import com.pitahmzalendo.kejafy.feature.messaging.domain.usecase.GetConversationsUseCase
import com.pitahmzalendo.kejafy.feature.messaging.domain.usecase.GetMessagesUseCase
import com.pitahmzalendo.kejafy.feature.messaging.domain.usecase.SendMessageUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ChatViewModel(
    private val getConversationsUseCase: GetConversationsUseCase,
    private val getMessagesUseCase: GetMessagesUseCase,
    private val sendMessageUseCase: SendMessageUseCase,
    private val listingRepository: ListingRepository
) : ViewModel() {

    private val _listState = MutableStateFlow(ConversationListUiState())
    val listState: StateFlow<ConversationListUiState> = _listState.asStateFlow()

    private val _chatState = MutableStateFlow(ChatUiState())
    val chatState: StateFlow<ChatUiState> = _chatState.asStateFlow()

    private var pollJob: Job? = null

    fun loadConversations(refresh: Boolean = false) {
        _listState.update { it.copy(isLoading = it.conversations.isEmpty() && !refresh, isRefreshing = refresh, error = null) }
        viewModelScope.launch {
            getConversationsUseCase()
                .onSuccess { list -> _listState.update { it.copy(conversations = list, isLoading = false, isRefreshing = false) } }
                .onFailure { e -> _listState.update { it.copy(error = e.userMessage(), isLoading = false, isRefreshing = false) } }
        }
    }

    /** Opens a chat and keeps it fresh (every 5 s) until [closeChat]. */
    fun openChat(conversationId: Long) {
        if (_chatState.value.conversationId != conversationId) {
            _chatState.value = ChatUiState(
                conversationId = conversationId,
                conversation = _listState.value.conversations.firstOrNull { it.id == conversationId },
                isLoading = true
            )
        }
        if (_chatState.value.conversation == null) {
            // Opened straight from a listing; fetch the list for the header.
            viewModelScope.launch {
                getConversationsUseCase().onSuccess { list ->
                    _listState.update { it.copy(conversations = list) }
                    _chatState.update { s -> s.copy(conversation = list.firstOrNull { it.id == conversationId }) }
                }
            }
        }
        pollJob?.cancel()
        pollJob = viewModelScope.launch {
            while (isActive) {
                refreshMessages(conversationId)
                delay(5_000)
            }
        }
    }

    fun closeChat() {
        pollJob?.cancel()
        // Unread counts change once a chat has been read.
        loadConversations(refresh = true)
    }

    private suspend fun refreshMessages(conversationId: Long) {
        getMessagesUseCase(conversationId)
            .onSuccess { list ->
                _chatState.update { s ->
                    if (s.conversationId != conversationId) s
                    else s.copy(messages = list + s.messages.filter { it.isPending }, isLoading = false, error = null)
                }
            }
            .onFailure { e ->
                _chatState.update { s -> if (s.messages.isEmpty()) s.copy(isLoading = false, error = e.userMessage()) else s }
            }
    }

    fun sendMessage(conversationId: Long, body: String) {
        val text = body.trim()
        if (text.isEmpty()) return
        val pending = Message(
            id = -System.nanoTime(),
            senderName = "You",
            isMine = true,
            body = text,
            sentAt = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).format(Date()),
            isPending = true
        )
        _chatState.update { it.copy(messages = it.messages + pending) }
        viewModelScope.launch {
            sendMessageUseCase(conversationId, text)
                .onSuccess { sent ->
                    _chatState.update { s -> s.copy(messages = s.messages.map { if (it.id == pending.id) sent else it }) }
                }
                .onFailure { e ->
                    _chatState.update { s ->
                        s.copy(
                            messages = s.messages.filterNot { it.id == pending.id },
                            message = e.userMessage("Message not sent. Please try again.")
                        )
                    }
                }
        }
    }

    fun messageShown() = _chatState.update { it.copy(message = null) }

    /** Reports the person on the other side of the open chat (sellers only, the backend checks). */
    fun reportOtherParticipant(reason: ReportReason, details: String?) {
        val otherId = _chatState.value.conversation?.otherParticipantId ?: return
        viewModelScope.launch {
            listingRepository.reportAgent(otherId, reason, details)
                .onSuccess { _chatState.update { it.copy(message = "Thanks. Our team will look into it. Track it under Profile → My reports.") } }
                .onFailure { e -> _chatState.update { it.copy(message = e.userMessage("Couldn't send the report.")) } }
        }
    }
}
