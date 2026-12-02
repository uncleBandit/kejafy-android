package com.pitahmzalendo.kejafy.feature.listings.data.remote

import com.pitahmzalendo.kejafy.feature.listings.data.remote.dto.ListingFeedItemDto
import com.pitahmzalendo.kejafy.feature.listings.data.remote.dto.PageDto
import retrofit2.http.GET
import retrofit2.http.Query

/** Reels are the videos on feed listings; the backend has no separate reels endpoint. */
interface ReelApi {

    @GET("api/v1/feed")
    suspend fun getFeed(
        @Query("page") page: Int? = null,
        @Query("size") size: Int? = null
    ): PageDto<ListingFeedItemDto>

    /** The feed narrowed to rentals or sales; same cards and paging as [getFeed]. */
    @GET("api/v1/feed/search")
    suspend fun getFilteredFeed(
        @Query("purpose") purpose: String,
        @Query("page") page: Int? = null,
        @Query("size") size: Int? = null
    ): PageDto<ListingFeedItemDto>
}
