package com.pitahmzalendo.kejafy.feature.profile.domain

import com.pitahmzalendo.kejafy.feature.listings.domain.model.PropertyType
import com.pitahmzalendo.kejafy.feature.listings.domain.model.ListingType
import com.pitahmzalendo.kejafy.feature.listings.domain.model.ListingFilters
import com.pitahmzalendo.kejafy.core.auth.UserRole
import com.pitahmzalendo.kejafy.feature.agent.domain.model.SellerType
import java.math.BigDecimal

data class UserProfile(
    val id: Long,
    val firstName: String,
    val lastName: String,
    val email: String,
    val phoneNumber: String?,
    val avatarUrl: String?,
    val role: UserRole,
    /** Set once an agent application is approved; null for home seekers. */
    val sellerType: SellerType? = null
) {
    val fullName get() = "$firstName $lastName".trim()
}

/**
 * A seller plan on offer. Plans are managed by admins on the server, so
 * they're identified by [code] (e.g. "STARTER"), never by a fixed list here.
 * Having no plan is the free tier. Home seekers never pay.
 */
data class PlanOption(
    val code: String,
    val name: String,
    val description: String?,
    val amount: BigDecimal,
    val currency: String,
    /** Active listings allowed; null means unlimited. */
    val listingLimit: Int?,
    /** How long one purchase lasts. */
    val durationMonths: Int,
    /** False only in the admin list: a plan no longer on sale. */
    val isActive: Boolean = true,
    val displayOrder: Int = 0
)

data class Membership(
    /** The launch free period: every seller is unlimited and plans can't be bought yet. */
    val freePeriodActive: Boolean,
    val freePeriodEndsAt: String?,
    /** False with planCode == null means the free tier. */
    val active: Boolean,
    val planCode: String?,
    val planName: String?,
    /** ISO-8601 instant, e.g. 2027-01-02T08:15:00Z. */
    val expiresAt: String?,
    /** Listings allowed PUBLISHED or PENDING_REVIEW at once; null means unlimited. */
    val listingLimit: Int?,
    /** How many of the seller's listings count toward [listingLimit] now. */
    val activeListings: Int,
    val freeListingLimit: Int,
    val canBuyPlans: Boolean,
    val plans: List<PlanOption>
) {
    val isUnlimited get() = listingLimit == null
    val atLimit get() = listingLimit != null && activeListings >= listingLimit
    val planLabel get() = when {
        freePeriodActive -> "Launch"
        active -> planName ?: planCode ?: "Paid"
        else -> "Free"
    }
}

/** Paid time at the top of the feed for one live listing. Managed by admins. */
data class FeaturedPackage(
    val code: String,
    val name: String,
    val description: String?,
    val amount: BigDecimal,
    val currency: String,
    val durationDays: Int,
    val isActive: Boolean = true,
    val displayOrder: Int = 0
)

enum class PaymentState { PENDING, SUCCEEDED, FAILED, EXPIRED }

data class PaymentUpdate(val state: PaymentState, val receipt: String?, val failureReason: String?)

interface AccountRepository {
    suspend fun getProfile(): Result<UserProfile>
    suspend fun updateProfile(firstName: String, lastName: String, phoneNumber: String?, avatarUrl: String?): Result<UserProfile>
    suspend fun getMembership(): Result<Membership>
    /** Sends the M-Pesa PIN prompt to [phoneNumber]; returns the transaction to poll. */
    suspend fun payWithMpesa(planCode: String, phoneNumber: String): Result<Long>
    suspend fun getFeaturedPackages(): Result<List<FeaturedPackage>>
    /** Pays to feature [listingId]; returns the transaction to poll. */
    suspend fun payForFeature(listingId: Long, packageCode: String, phoneNumber: String): Result<Long>
    suspend fun getPaymentStatus(transactionId: Long): Result<PaymentUpdate>
    /** Starts a card payment for a seller plan, to finish in Stripe's PaymentSheet. */
    suspend fun startCardPayment(planCode: String): Result<CardCheckout>
    suspend fun startFeatureCardPayment(listingId: Long, packageCode: String): Result<CardCheckout>
    suspend fun getHomePreferences(): Result<HomePreferences>
    /** Replaces everything saved: a null field means "no preference". */
    suspend fun saveHomePreferences(preferences: HomePreferences): Result<HomePreferences>
}

/** What Stripe's PaymentSheet needs; [transactionId] is ours, polled afterwards. */
data class CardCheckout(val transactionId: Long, val clientSecret: String, val publishableKey: String)

/** What the user is looking for. Invest browses homes for sale, like Buy. */
enum class HomeIntent(val label: String) {
    RENT("Rent"),
    BUY("Buy"),
    INVEST("Invest");

    val listingType: ListingType get() = if (this == RENT) ListingType.RENT else ListingType.SALE
}

/**
 * Saved on the account (GET/PUT /api/v1/users/me/preferences) and used as
 * Explore's starting filters. [saved] is false until the user sets any.
 */
data class HomePreferences(
    val saved: Boolean = false,
    val intent: HomeIntent? = null,
    val neighbourhood: String? = null,
    val propertyTypes: Set<PropertyType> = emptySet(),
    /** Whole KES. */
    val minPrice: Long? = null,
    val maxPrice: Long? = null,
    /** 0 = studio or bigger. */
    val minBedrooms: Int? = null,
    val notificationsEnabled: Boolean = false
) {
    /** The search filters these preferences stand for. */
    fun toFilters() = ListingFilters(
        listingType = intent?.listingType,
        propertyTypes = propertyTypes,
        minPrice = minPrice,
        maxPrice = maxPrice,
        bedrooms = minBedrooms
    )

    val isEmpty: Boolean
        get() = intent == null && neighbourhood.isNullOrBlank() && propertyTypes.isEmpty() &&
            minPrice == null && maxPrice == null && minBedrooms == null
}
