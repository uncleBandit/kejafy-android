package com.pitahmzalendo.kejafy.feature.listings.data.remote.dto

data class CommentDto(
    val id: Long,
    val listingId: Long,
    val authorId: Long,
    val authorName: String,
    val authorAvatarUrl: String?,
    val parentCommentId: Long?,
    val body: String,
    val deleted: Boolean,
    val createdAt: String,
    val updatedAt: String?
)
