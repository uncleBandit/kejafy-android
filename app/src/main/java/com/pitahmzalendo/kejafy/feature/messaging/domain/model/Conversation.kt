package com.pitahmzalendo.kejafy.feature.messaging.domain.model

data class Conversation(
    val id: Long,
    val otherParticipantId: Long? = null,
    val otherParticipantName: String,
    val otherParticipantAvatarUrl: String?,
    /** Null when the server didn't say; treated as a seller, since most chats are buyers asking one. */
    val otherParticipantIsSeller: Boolean? = null,
    val lastMessage: String?,
    val lastMessageAt: String?,
    val unreadCount: Long,
    val listingId: Long? = null,
    val listingTitle: String? = null
)

/** The seller's id when the other side is the seller, so their profile can open; null for a buyer. */
val Conversation.sellerProfileId: Long?
    get() = otherParticipantId?.takeIf { otherParticipantIsSeller != false }
