package com.pitahmzalendo.kejafy.feature.listings.data.remote.dto

/**
 * A Spring Data `Page` as the backend serializes it. Depending on the
 * backend's page serialization mode, the paging info is either nested
 * under `page` or flattened next to `content`, so both shapes are read.
 */
data class PageDto<T>(
    val content: List<T>?,
    val page: PageMetadataDto?,
    val number: Int?,
    val totalPages: Int?,
    val last: Boolean?
) {
    val items: List<T> get() = content.orEmpty()

    val pageNumber: Int get() = page?.number ?: number ?: 0

    val hasMore: Boolean
        get() = page?.let { it.number + 1 < it.totalPages }
            ?: last?.not()
            ?: totalPages?.let { pageNumber + 1 < it }
            ?: false
}

data class PageMetadataDto(
    val size: Int,
    val number: Int,
    val totalElements: Long,
    val totalPages: Int
)
