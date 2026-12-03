package com.pitahmzalendo.kejafy.feature.messaging.domain.model

data class Conversation(
    val id: Long,
    val otherParticipantId: Long? = null,
    val otherParticipantName: String,
    val otherParticipantAvatarUrl: String?,
    val lastMessage: String?,
    val lastMessageAt: String?,
    val unreadCount: Long,
    val listingId: Long? = null,
    val listingTitle: String? = null
)
