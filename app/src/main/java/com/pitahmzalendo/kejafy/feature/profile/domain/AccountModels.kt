package com.pitahmzalendo.kejafy.feature.profile.domain

import com.pitahmzalendo.kejafy.core.auth.UserRole
import java.math.BigDecimal

data class UserProfile(
    val id: Long,
    val firstName: String,
    val lastName: String,
    val email: String,
    val phoneNumber: String?,
    val avatarUrl: String?,
    val role: UserRole
) {
    val fullName get() = "$firstName $lastName".trim()
}

enum class MembershipPlan(val label: String, val period: String) {
    MONTHLY("Monthly", "month"),
    YEARLY("Yearly", "year")
}

data class PlanPrice(val plan: MembershipPlan, val amount: BigDecimal, val currency: String)

data class Membership(
    val active: Boolean,
    val plan: MembershipPlan?,
    /** ISO-8601 instant, e.g. 2027-01-02T08:15:00Z. */
    val expiresAt: String?,
    val plans: List<PlanPrice>
)

enum class PaymentState { PENDING, SUCCEEDED, FAILED, EXPIRED }

data class PaymentUpdate(val state: PaymentState, val receipt: String?, val failureReason: String?)

interface AccountRepository {
    suspend fun getProfile(): Result<UserProfile>
    suspend fun updateProfile(firstName: String, lastName: String, phoneNumber: String?, avatarUrl: String?): Result<UserProfile>
    suspend fun getMembership(): Result<Membership>
    /** Sends the M-Pesa PIN prompt to [phoneNumber]; returns the transaction to poll. */
    suspend fun payWithMpesa(plan: MembershipPlan, phoneNumber: String): Result<Long>
    suspend fun getPaymentStatus(transactionId: Long): Result<PaymentUpdate>
}
