package com.pitahmzalendo.kejafy.feature.listings.data.remote

import com.pitahmzalendo.kejafy.feature.listings.data.remote.dto.CommentDto
import com.pitahmzalendo.kejafy.feature.listings.data.remote.dto.ListingFeedItemDto
import com.pitahmzalendo.kejafy.feature.listings.data.remote.dto.PageDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface ListingApi {

    @GET("api/v1/feed/{id}")
    suspend fun getListing(
        @Path("id") id: Long
    ): ListingFeedItemDto

    @GET("api/v1/feed")
    suspend fun getFeed(
        @Query("page") page: Int? = null,
        @Query("size") size: Int? = null
    ): PageDto<ListingFeedItemDto>

    @GET("api/v1/feed/search")
    suspend fun searchListings(
        @Query("purpose") purpose: String? = null,
        @Query("propertyType") propertyType: String? = null,
        @Query("minPrice") minPrice: Long? = null,
        @Query("maxPrice") maxPrice: Long? = null,
        @Query("minBedrooms") minBedrooms: Int? = null,
        @Query("minBathrooms") minBathrooms: Int? = null,
        @Query("neighbourhood") neighbourhood: String? = null,
        @Query("lat") latitude: Double? = null,
        @Query("lng") longitude: Double? = null,
        @Query("radiusKm") radiusKm: Double? = null,
        @Query("sort") sort: String? = null,
        @Query("page") page: Int? = null,
        @Query("size") size: Int? = null
    ): PageDto<ListingFeedItemDto>

    /** Oldest first. */
    @GET("api/v1/listings/{id}/comments")
    suspend fun getComments(
        @Path("id") listingId: Long,
        @Query("size") size: Int = 50
    ): PageDto<CommentDto>

    @POST("api/v1/listings/{id}/like")
    suspend fun like(@Path("id") listingId: Long): Response<Unit>

    @DELETE("api/v1/listings/{id}/like")
    suspend fun unlike(@Path("id") listingId: Long): Response<Unit>

    @POST("api/v1/listings/{id}/comments")
    suspend fun postComment(@Path("id") listingId: Long, @Body request: CreateCommentDto): CommentDto

    /** The comment's author or an admin. */
    @DELETE("api/v1/listings/{id}/comments/{commentId}")
    suspend fun deleteComment(@Path("id") listingId: Long, @Path("commentId") commentId: Long): Response<Unit>

    @POST("api/v1/reports/listings/{id}")
    suspend fun reportListing(@Path("id") listingId: Long, @Body request: CreateReportDto): Response<Unit>

    @POST("api/v1/reports/agents/{id}")
    suspend fun reportAgent(@Path("id") agentId: Long, @Body request: CreateReportDto): Response<Unit>

    @GET("api/v1/reports/mine")
    suspend fun getMyReports(@Query("size") size: Int = 50): PageDto<MyReportDto>

    /** A seller's public profile; 404 if they don't sell or are suspended. */
    @GET("api/v1/feed/sellers/{id}")
    suspend fun getSeller(@Path("id") sellerId: Long): SellerProfileDto

    /** A seller's published listings, featured first. */
    @GET("api/v1/feed/sellers/{id}/listings")
    suspend fun getSellerListings(
        @Path("id") sellerId: Long,
        @Query("page") page: Int? = null,
        @Query("size") size: Int? = null
    ): PageDto<ListingFeedItemDto>

    /** Featured right now (paid promotion), for the featured strip. */
    @GET("api/v1/feed/featured")
    suspend fun getFeatured(@Query("size") size: Int = 10): PageDto<ListingFeedItemDto>
}

data class CreateCommentDto(val body: String, val parentCommentId: Long?)

data class CreateReportDto(val reason: String, val details: String?)

data class MyReportDto(
    val id: Long,
    val targetType: String?,
    val reportedListingId: Long?,
    val reportedListingTitle: String?,
    val reportedAgentId: Long?,
    val reportedAgentName: String?,
    val reason: String?,
    val details: String?,
    val status: String?,
    val resolutionNotes: String?,
    val createdAt: String?,
    val reviewedAt: String?
)

data class SellerProfileDto(
    val id: Long,
    val name: String?,
    val avatarUrl: String?,
    val sellerType: String?,
    /** yyyy-MM-dd */
    val memberSince: String?,
    val liveListings: Long,
    val verifiedListings: Long,
    val locked: Boolean
)
