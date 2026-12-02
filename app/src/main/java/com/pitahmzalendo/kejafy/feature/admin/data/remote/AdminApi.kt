package com.pitahmzalendo.kejafy.feature.admin.data.remote

import com.pitahmzalendo.kejafy.feature.agent.data.remote.dto.AgentApplicationDto
import com.pitahmzalendo.kejafy.feature.agent.data.remote.dto.AgentListingDto
import com.pitahmzalendo.kejafy.feature.listings.data.remote.dto.PageDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

data class ReasonDto(val reason: String?)

data class ReportDto(
    val id: Long,
    val targetType: String,
    val reportedListingId: Long?,
    val reportedListingTitle: String?,
    val reportedAgentId: Long?,
    val reportedAgentName: String?,
    val reporterName: String?,
    val reason: String,
    val details: String?,
    val status: String,
    val createdAt: String?
)

data class ReviewReportDto(val status: String, val resolutionNotes: String?, val takeDownListing: Boolean)

interface AdminApi {

    @GET("api/v1/admin/agent-applications/pending")
    suspend fun getPendingApplications(@Query("size") size: Int = 100): PageDto<AgentApplicationDto>

    @POST("api/v1/admin/agent-applications/{id}/approve")
    suspend fun approveApplication(@Path("id") id: Long): AgentApplicationDto

    @POST("api/v1/admin/agent-applications/{id}/reject")
    suspend fun rejectApplication(@Path("id") id: Long, @Body body: ReasonDto): AgentApplicationDto

    @GET("api/v1/admin/listings/pending")
    suspend fun getPendingListings(@Query("size") size: Int = 100): PageDto<AgentListingDto>

    @POST("api/v1/admin/listings/{id}/approve")
    suspend fun approveListing(@Path("id") id: Long): AgentListingDto

    @POST("api/v1/admin/listings/{id}/reject")
    suspend fun rejectListing(@Path("id") id: Long, @Body body: ReasonDto): AgentListingDto

    @GET("api/v1/admin/reports/pending")
    suspend fun getPendingReports(@Query("size") size: Int = 100): PageDto<ReportDto>

    @POST("api/v1/admin/reports/{id}/review")
    suspend fun reviewReport(@Path("id") id: Long, @Body body: ReviewReportDto): ReportDto

    @GET("api/v1/admin/reports/flagged-listings")
    suspend fun getFlaggedListings(@Query("size") size: Int = 100): PageDto<AgentListingDto>
}
