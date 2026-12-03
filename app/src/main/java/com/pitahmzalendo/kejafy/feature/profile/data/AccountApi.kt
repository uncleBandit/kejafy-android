package com.pitahmzalendo.kejafy.feature.profile.data

import retrofit2.http.PUT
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
    val role: String,
    val sellerType: String? = null
)

/** Only non-null fields change. */
data class UpdateProfileDto(val firstName: String?, val lastName: String?, val phoneNumber: String?, val avatarUrl: String?)

/** A seller plan as the server sends it. listingLimit null = unlimited. Also used by the admin API. */
data class SellerPlanDto(
    val code: String,
    val name: String,
    val description: String?,
    val price: BigDecimal,
    val currency: String,
    val listingLimit: Int?,
    val unlimitedListings: Boolean,
    val durationMonths: Int,
    val active: Boolean,
    val displayOrder: Int
)

data class FeaturedPackageDto(
    val code: String,
    val name: String,
    val description: String?,
    val price: BigDecimal,
    val currency: String,
    val durationDays: Int,
    val active: Boolean,
    val displayOrder: Int
)

data class MembershipDto(
    val freePeriodActive: Boolean,
    val freePeriodEndsAt: String?,
    val active: Boolean,
    val plan: String?,
    val planName: String?,
    val expiresAt: String?,
    val listingLimit: Int?,
    val activeListings: Long,
    val freeListingLimit: Int,
    val canBuyPlans: Boolean,
    val plans: List<SellerPlanDto>?
)

data class MpesaPaymentRequestDto(val plan: String, val phoneNumber: String)

data class FeaturedMpesaPaymentRequestDto(val listingId: Long, val featuredPackage: String, val phoneNumber: String)

data class CardPaymentRequestDto(val plan: String)

data class FeaturedCardPaymentRequestDto(val listingId: Long, val featuredPackage: String)

/** A Stripe PaymentIntent for PaymentSheet; card details never touch our backend. */
data class CardPaymentDto(val transactionId: Long, val clientSecret: String, val publishableKey: String)

data class MpesaPaymentDto(val transactionId: Long, val checkoutRequestId: String?, val message: String?)

data class PaymentStatusDto(val transactionId: Long, val status: String, val plan: String?, val providerReceipt: String?, val failureReason: String?)

/** Mirrors the backend's HomePreferencesResponse / UpdateHomePreferencesRequest. */
data class HomePreferencesDto(
    val saved: Boolean = false,
    val intent: String? = null,
    val neighbourhood: String? = null,
    val propertyTypes: List<String>? = null,
    val minPrice: java.math.BigDecimal? = null,
    val maxPrice: java.math.BigDecimal? = null,
    val minBedrooms: Int? = null,
    val notificationsEnabled: Boolean? = null
)

interface AccountApi {
    @GET("api/v1/users/me/preferences")
    suspend fun getHomePreferences(): HomePreferencesDto

    @PUT("api/v1/users/me/preferences")
    suspend fun saveHomePreferences(@Body body: HomePreferencesDto): HomePreferencesDto

    @GET("api/v1/users/me")
    suspend fun getProfile(): UserProfileDto

    @PATCH("api/v1/users/me")
    suspend fun updateProfile(@Body request: UpdateProfileDto): UserProfileDto

    @GET("api/v1/subscriptions/me")
    suspend fun getMembership(): MembershipDto

    @POST("api/v1/payments/mpesa/initiate")
    suspend fun payWithMpesa(@Body request: MpesaPaymentRequestDto): MpesaPaymentDto

    @GET("api/v1/featured/packages")
    suspend fun getFeaturedPackages(): List<FeaturedPackageDto>

    @POST("api/v1/payments/featured/mpesa/initiate")
    suspend fun payForFeature(@Body request: FeaturedMpesaPaymentRequestDto): MpesaPaymentDto

    @POST("api/v1/payments/stripe/initiate")
    suspend fun payByCard(@Body request: CardPaymentRequestDto): CardPaymentDto

    @POST("api/v1/payments/featured/stripe/initiate")
    suspend fun payForFeatureByCard(@Body request: FeaturedCardPaymentRequestDto): CardPaymentDto

    @GET("api/v1/payments/{id}/status")
    suspend fun getPaymentStatus(@Path("id") transactionId: Long): PaymentStatusDto
}

fun SellerPlanDto.toDomain() = com.pitahmzalendo.kejafy.feature.profile.domain.PlanOption(
    code = code,
    name = name,
    description = description,
    amount = price,
    currency = currency,
    listingLimit = if (unlimitedListings) null else listingLimit,
    durationMonths = durationMonths,
    isActive = active,
    displayOrder = displayOrder
)

fun FeaturedPackageDto.toDomain() = com.pitahmzalendo.kejafy.feature.profile.domain.FeaturedPackage(
    code = code,
    name = name,
    description = description,
    amount = price,
    currency = currency,
    durationDays = durationDays,
    isActive = active,
    displayOrder = displayOrder
)
