package com.pitahmzalendo.kejafy.feature.profile.data

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import java.math.BigDecimal

data class UserProfileDto(
    val id: Long,
    val firstName: String?,
    val lastName: String?,
    val email: String,
    val phoneNumber: String?,
    val avatarUrl: String?,
    val role: String
)

/** Only non-null fields change. */
data class UpdateProfileDto(val firstName: String?, val lastName: String?, val phoneNumber: String?, val avatarUrl: String?)

data class PlanPriceDto(val plan: String, val amount: BigDecimal, val currency: String)

data class MembershipDto(val active: Boolean, val plan: String?, val expiresAt: String?, val plans: List<PlanPriceDto>)

data class MpesaPaymentRequestDto(val plan: String, val phoneNumber: String)

data class MpesaPaymentDto(val transactionId: Long, val checkoutRequestId: String?, val message: String?)

data class PaymentStatusDto(val transactionId: Long, val status: String, val plan: String?, val providerReceipt: String?, val failureReason: String?)

interface AccountApi {
    @GET("api/v1/users/me")
    suspend fun getProfile(): UserProfileDto

    @PATCH("api/v1/users/me")
    suspend fun updateProfile(@Body request: UpdateProfileDto): UserProfileDto

    @GET("api/v1/subscriptions/me")
    suspend fun getMembership(): MembershipDto

    @POST("api/v1/payments/mpesa/initiate")
    suspend fun payWithMpesa(@Body request: MpesaPaymentRequestDto): MpesaPaymentDto

    @GET("api/v1/payments/{id}/status")
    suspend fun getPaymentStatus(@Path("id") transactionId: Long): PaymentStatusDto
}
