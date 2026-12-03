package com.pitahmzalendo.kejafy.feature.admin.data.remote

import com.pitahmzalendo.kejafy.feature.agent.data.remote.dto.SellerStandingDto
import com.pitahmzalendo.kejafy.feature.agent.data.remote.dto.AgentApplicationDto
import com.pitahmzalendo.kejafy.feature.agent.data.remote.dto.AgentListingDto
import com.pitahmzalendo.kejafy.feature.listings.data.remote.dto.PageDto
import retrofit2.http.Body
import retrofit2.http.Streaming
import retrofit2.Response
import okhttp3.ResponseBody
import com.pitahmzalendo.kejafy.feature.agent.data.remote.dto.EnvironmentRequestDto
import com.pitahmzalendo.kejafy.feature.profile.data.FeaturedPackageDto
import com.pitahmzalendo.kejafy.feature.profile.data.SellerPlanDto
import java.math.BigDecimal
import retrofit2.http.DELETE
import retrofit2.http.PUT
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

data class SubscriptionSettingsDto(
    val freePeriodActive: Boolean,
    val freePeriodEndsAt: String?,
    val freeListingLimit: Int,
    val currency: String
)

/** freePeriodEndsAt null (or in the past) ends the free period now. */
data class SubscriptionSettingsRequestDto(val freePeriodEndsAt: String?, val freeListingLimit: Int)

/** code is only read when creating; it can't change afterwards. */
data class SellerPlanRequestDto(
    val code: String?,
    val name: String,
    val description: String?,
    val price: BigDecimal,
    val listingLimit: Int?,
    val unlimitedListings: Boolean,
    val durationMonths: Int,
    val displayOrder: Int,
    val active: Boolean
)

data class FeaturedPackageRequestDto(
    val code: String?,
    val name: String,
    val description: String?,
    val price: BigDecimal,
    val durationDays: Int,
    val displayOrder: Int,
    val active: Boolean
)

data class FeatureDaysDto(val days: Int)

data class VerifyListingRequestDto(val level: String, val evidence: List<String>, val documents: List<String>, val notes: String?)

data class RevokeVerificationRequestDto(val reason: String, val misleading: Boolean)

data class IssueStrikeRequestDto(val notes: String)

data class LiftStrikeRequestDto(val reason: String)

data class VerificationEventDto(
    val id: Long,
    val action: String,
    val level: String?,
    val evidence: List<String>?,
    val documents: List<String>?,
    val notes: String?,
    val reviewerName: String?,
    val createdAt: String?
)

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

    // ---- Plans & pricing

    @GET("api/v1/admin/subscriptions/settings")
    suspend fun getSubscriptionSettings(): SubscriptionSettingsDto

    @PUT("api/v1/admin/subscriptions/settings")
    suspend fun updateSubscriptionSettings(@Body body: SubscriptionSettingsRequestDto): SubscriptionSettingsDto

    @GET("api/v1/admin/subscriptions/plans")
    suspend fun getPlans(): List<SellerPlanDto>

    @POST("api/v1/admin/subscriptions/plans")
    suspend fun createPlan(@Body body: SellerPlanRequestDto): SellerPlanDto

    @PUT("api/v1/admin/subscriptions/plans/{code}")
    suspend fun updatePlan(@Path("code") code: String, @Body body: SellerPlanRequestDto): SellerPlanDto

    @GET("api/v1/admin/featured/packages")
    suspend fun getFeaturedPackages(): List<FeaturedPackageDto>

    @POST("api/v1/admin/featured/packages")
    suspend fun createFeaturedPackage(@Body body: FeaturedPackageRequestDto): FeaturedPackageDto

    @PUT("api/v1/admin/featured/packages/{code}")
    suspend fun updateFeaturedPackage(@Path("code") code: String, @Body body: FeaturedPackageRequestDto): FeaturedPackageDto

    /** Free featured time, added on top of any time left. */
    @POST("api/v1/admin/featured/listings/{id}")
    suspend fun featureListing(@Path("id") listingId: Long, @Body body: FeatureDaysDto): AgentListingDto

    /** Stops featuring now; any time left, paid or not, is removed. */
    @DELETE("api/v1/admin/featured/listings/{id}")
    suspend fun unfeatureListing(@Path("id") listingId: Long): AgentListingDto

    // Verification: earned trust, set by admins only.
    @POST("api/v1/admin/verification/listings/{id}/verify")
    suspend fun verifyListing(@Path("id") listingId: Long, @Body body: VerifyListingRequestDto): AgentListingDto

    @POST("api/v1/admin/verification/listings/{id}/revoke")
    suspend fun revokeVerification(@Path("id") listingId: Long, @Body body: RevokeVerificationRequestDto): AgentListingDto

    @GET("api/v1/admin/verification/listings/{id}/history")
    suspend fun verificationHistory(@Path("id") listingId: Long): List<VerificationEventDto>

    /** Force-unpublish a live listing. */
    @POST("api/v1/admin/listings/{id}/archive")
    suspend fun archiveListing(@Path("id") listingId: Long): AgentListingDto

    /** Official scores (source ADMIN_ASSESSED); allowed while the listing is live. */
    @PUT("api/v1/admin/listings/{id}/environment-profile")
    suspend fun updateEnvironmentProfile(@Path("id") listingId: Long, @Body body: EnvironmentRequestDto): AgentListingDto

    /** Redirects to a 5-minute link for a private file; the final URL is what we want. */
    @Streaming
    @GET("api/v1/admin/uploads/view")
    suspend fun viewPrivateFile(@Query("ref") reference: String): Response<ResponseBody>

    // Seller standing (strikes).
    @GET("api/v1/admin/standing/sellers/{id}")
    suspend fun getSellerStanding(@Path("id") sellerId: Long): SellerStandingDto

    /** notes are shown to the seller. */
    @POST("api/v1/admin/standing/sellers/{id}/strikes")
    suspend fun issueStrike(@Path("id") sellerId: Long, @Body body: IssueStrikeRequestDto): SellerStandingDto

    @POST("api/v1/admin/standing/strikes/{id}/lift")
    suspend fun liftStrike(@Path("id") strikeId: Long, @Body body: LiftStrikeRequestDto): SellerStandingDto
}
