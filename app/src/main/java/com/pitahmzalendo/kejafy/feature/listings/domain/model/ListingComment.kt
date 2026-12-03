package com.pitahmzalendo.kejafy.feature.listings.domain.model

/** A question or answer under a listing. [parentId] is set on replies. */
data class ListingComment(
    val id: Long,
    val authorId: Long?,
    val authorName: String,
    val authorAvatarUrl: String?,
    val body: String,
    /** ISO-8601 local date-time from the backend, e.g. 2026-12-02T07:07:12. */
    val createdAt: String,
    val parentId: Long?,
    val isDeleted: Boolean
)
