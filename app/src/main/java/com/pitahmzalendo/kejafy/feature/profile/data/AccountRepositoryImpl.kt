package com.pitahmzalendo.kejafy.feature.profile.data

import com.pitahmzalendo.kejafy.core.auth.UserRole
import com.pitahmzalendo.kejafy.feature.profile.domain.AccountRepository
import com.pitahmzalendo.kejafy.feature.profile.domain.Membership
import com.pitahmzalendo.kejafy.feature.profile.domain.MembershipPlan
import com.pitahmzalendo.kejafy.feature.profile.domain.PaymentState
import com.pitahmzalendo.kejafy.feature.profile.domain.PaymentUpdate
import com.pitahmzalendo.kejafy.feature.profile.domain.PlanPrice
import com.pitahmzalendo.kejafy.feature.profile.domain.UserProfile

class AccountRepositoryImpl(private val api: AccountApi) : AccountRepository {

    override suspend fun getProfile() = runCatching { api.getProfile().toDomain() }

    override suspend fun updateProfile(firstName: String, lastName: String, phoneNumber: String?, avatarUrl: String?) = runCatching {
        api.updateProfile(UpdateProfileDto(firstName.trim(), lastName.trim(), phoneNumber?.trim()?.ifBlank { null }, avatarUrl)).toDomain()
    }

    override suspend fun getMembership() = runCatching {
        val dto = api.getMembership()
        Membership(
            active = dto.active,
            plan = dto.plan?.toPlan(),
            expiresAt = dto.expiresAt,
            plans = dto.plans.mapNotNull { p -> p.plan.toPlan()?.let { PlanPrice(it, p.amount, p.currency) } }
        )
    }

    override suspend fun payWithMpesa(plan: MembershipPlan, phoneNumber: String) = runCatching {
        api.payWithMpesa(MpesaPaymentRequestDto(plan.name, phoneNumber.replace(" ", ""))).transactionId
    }

    override suspend fun getPaymentStatus(transactionId: Long) = runCatching {
        val dto = api.getPaymentStatus(transactionId)
        PaymentUpdate(
            state = PaymentState.entries.firstOrNull { it.name == dto.status } ?: PaymentState.PENDING,
            receipt = dto.providerReceipt,
            failureReason = dto.failureReason
        )
    }

    private fun String.toPlan() = MembershipPlan.entries.firstOrNull { it.name == this }

    private fun UserProfileDto.toDomain() = UserProfile(
        id = id,
        firstName = firstName.orEmpty(),
        lastName = lastName.orEmpty(),
        email = email,
        phoneNumber = phoneNumber,
        avatarUrl = avatarUrl,
        role = UserRole.entries.firstOrNull { it.name == role } ?: UserRole.CUSTOMER
    )
}
