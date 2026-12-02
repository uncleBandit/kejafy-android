package com.pitahmzalendo.kejafy.feature.messaging.domain.model

data class Message(
    val id: Long,
    val senderName: String,
    val isMine: Boolean,
    val body: String,
    val sentAt: String,
    /** Shown immediately while the send is in flight. */
    val isPending: Boolean = false
)
