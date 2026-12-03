package com.pitahmzalendo.kejafy.feature.agent.data.remote

import com.pitahmzalendo.kejafy.feature.agent.data.remote.dto.SellerStandingDto
import com.pitahmzalendo.kejafy.feature.agent.data.remote.dto.AddAmenityRequestDto
import com.pitahmzalendo.kejafy.feature.agent.data.remote.dto.AddVideoRequestDto
import com.pitahmzalendo.kejafy.feature.agent.data.remote.dto.AgentApplicationDto
import com.pitahmzalendo.kejafy.feature.agent.data.remote.dto.AgentApplicationRequestDto
import com.pitahmzalendo.kejafy.feature.agent.data.remote.dto.AgentListingDto
import com.pitahmzalendo.kejafy.feature.agent.data.remote.dto.CreateUploadRequestDto
import com.pitahmzalendo.kejafy.feature.agent.data.remote.dto.EnvironmentRequestDto
import com.pitahmzalendo.kejafy.feature.agent.data.remote.dto.ListingFieldsDto
import com.pitahmzalendo.kejafy.feature.agent.data.remote.dto.UploadDto
import com.pitahmzalendo.kejafy.feature.listings.data.remote.dto.PageDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface AgentApi {

    @POST("api/v1/uploads")
    suspend fun createUpload(@Body request: CreateUploadRequestDto): UploadDto

    @POST("api/v1/agent-applications")
    suspend fun apply(@Body request: AgentApplicationRequestDto): AgentApplicationDto

    /** 404 when the user never applied. */
    @GET("api/v1/agent-applications/me")
    suspend fun getMyApplication(): AgentApplicationDto

    @GET("api/v1/agent/listings")
    suspend fun getMyListings(@Query("size") size: Int = 100): PageDto<AgentListingDto>

    @GET("api/v1/agent/listings/{id}")
    suspend fun getListing(@Path("id") id: Long): AgentListingDto

    @POST("api/v1/agent/listings")
    suspend fun createListing(@Body request: ListingFieldsDto): AgentListingDto

    @PATCH("api/v1/agent/listings/{id}")
    suspend fun updateListing(@Path("id") id: Long, @Body request: ListingFieldsDto): AgentListingDto

    @POST("api/v1/agent/listings/{id}/videos")
    suspend fun addVideo(@Path("id") id: Long, @Body request: AddVideoRequestDto): AgentListingDto

    @POST("api/v1/agent/listings/{id}/amenities")
    suspend fun addAmenity(@Path("id") id: Long, @Body request: AddAmenityRequestDto): AgentListingDto

    @DELETE("api/v1/agent/listings/{id}/amenities/{amenityId}")
    suspend fun removeAmenity(@Path("id") id: Long, @Path("amenityId") amenityId: Long): AgentListingDto

    @PUT("api/v1/agent/listings/{id}/environment-profile")
    suspend fun updateEnvironment(@Path("id") id: Long, @Body request: EnvironmentRequestDto): AgentListingDto

    @POST("api/v1/agent/listings/{id}/submit")
    suspend fun submit(@Path("id") id: Long): AgentListingDto

    @POST("api/v1/agent/listings/{id}/archive")
    suspend fun archive(@Path("id") id: Long): AgentListingDto

    /** The caller's strikes and what they currently block. */
    @GET("api/v1/standing/me")
    suspend fun getMyStanding(): SellerStandingDto
}
