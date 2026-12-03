package com.pitahmzalendo.kejafy.feature.profile.data

import com.pitahmzalendo.kejafy.feature.listings.domain.model.PropertyType
import com.pitahmzalendo.kejafy.feature.profile.domain.HomeIntent
import com.pitahmzalendo.kejafy.feature.profile.domain.HomePreferences
import com.pitahmzalendo.kejafy.feature.profile.domain.CardCheckout

import com.pitahmzalendo.kejafy.core.auth.UserRole
import com.pitahmzalendo.kejafy.feature.agent.domain.model.SellerType
import com.pitahmzalendo.kejafy.feature.profile.domain.AccountRepository
import com.pitahmzalendo.kejafy.feature.profile.domain.Membership
import com.pitahmzalendo.kejafy.feature.profile.domain.PaymentState
import com.pitahmzalendo.kejafy.feature.profile.domain.PaymentUpdate
import com.pitahmzalendo.kejafy.feature.profile.domain.UserProfile

class AccountRepositoryImpl(private val api: AccountApi) : AccountRepository {

    override suspend fun getProfile() = runCatching { api.getProfile().toDomain() }

    override suspend fun updateProfile(firstName: String, lastName: String, phoneNumber: String?, avatarUrl: String?) = runCatching {
        api.updateProfile(UpdateProfileDto(firstName.trim(), lastName.trim(), phoneNumber?.trim()?.ifBlank { null }, avatarUrl)).toDomain()
    }

    override suspend fun getMembership() = runCatching {
        val dto = api.getMembership()
        Membership(
            freePeriodActive = dto.freePeriodActive,
            freePeriodEndsAt = dto.freePeriodEndsAt,
            active = dto.active,
            planCode = dto.plan,
            planName = dto.planName,
            expiresAt = dto.expiresAt,
            listingLimit = dto.listingLimit,
            activeListings = dto.activeListings.toInt(),
            freeListingLimit = dto.freeListingLimit,
            canBuyPlans = dto.canBuyPlans,
            plans = dto.plans.orEmpty().map { it.toDomain() }.sortedBy { it.displayOrder }
        )
    }

    override suspend fun payWithMpesa(planCode: String, phoneNumber: String) = runCatching {
        api.payWithMpesa(MpesaPaymentRequestDto(planCode, phoneNumber.replace(" ", ""))).transactionId
    }

    override suspend fun getFeaturedPackages() = runCatching {
        api.getFeaturedPackages().map { it.toDomain() }.sortedBy { it.displayOrder }
    }

    override suspend fun payForFeature(listingId: Long, packageCode: String, phoneNumber: String) = runCatching {
        api.payForFeature(FeaturedMpesaPaymentRequestDto(listingId, packageCode, phoneNumber.replace(" ", ""))).transactionId
    }

    override suspend fun getPaymentStatus(transactionId: Long) = runCatching {
        val dto = api.getPaymentStatus(transactionId)
        PaymentUpdate(
            state = PaymentState.entries.firstOrNull { it.name == dto.status } ?: PaymentState.PENDING,
            receipt = dto.providerReceipt,
            failureReason = dto.failureReason
        )
    }

    private fun UserProfileDto.toDomain() = UserProfile(
        id = id,
        firstName = firstName.orEmpty(),
        lastName = lastName.orEmpty(),
        email = email,
        phoneNumber = phoneNumber,
        avatarUrl = avatarUrl,
        role = UserRole.entries.firstOrNull { it.name == role } ?: UserRole.CUSTOMER,
        sellerType = SellerType.entries.firstOrNull { it.name == sellerType }
    )

    override suspend fun startCardPayment(planCode: String) = runCatching {
        api.payByCard(CardPaymentRequestDto(planCode)).let { CardCheckout(it.transactionId, it.clientSecret, it.publishableKey) }
    }

    override suspend fun startFeatureCardPayment(listingId: Long, packageCode: String) = runCatching {
        api.payForFeatureByCard(FeaturedCardPaymentRequestDto(listingId, packageCode))
            .let { CardCheckout(it.transactionId, it.clientSecret, it.publishableKey) }
    }

    override suspend fun getHomePreferences() = runCatching { api.getHomePreferences().toDomain() }

    override suspend fun saveHomePreferences(preferences: HomePreferences) = runCatching {
        api.saveHomePreferences(
            HomePreferencesDto(
                intent = preferences.intent?.name,
                neighbourhood = preferences.neighbourhood?.trim()?.ifBlank { null },
                // The backend has no VILLA; send only types it knows.
                propertyTypes = preferences.propertyTypes.filter { it in BACKEND_PROPERTY_TYPES }.map { it.name },
                minPrice = preferences.minPrice?.toBigDecimal(),
                maxPrice = preferences.maxPrice?.toBigDecimal(),
                minBedrooms = preferences.minBedrooms,
                notificationsEnabled = preferences.notificationsEnabled
            )
        ).toDomain()
    }

    private fun HomePreferencesDto.toDomain() = HomePreferences(
        saved = saved,
        intent = HomeIntent.entries.firstOrNull { it.name == intent },
        neighbourhood = neighbourhood,
        propertyTypes = propertyTypes.orEmpty().mapNotNull { name -> PropertyType.entries.firstOrNull { it.name == name } }.toSet(),
        minPrice = minPrice?.toLong(),
        maxPrice = maxPrice?.toLong(),
        minBedrooms = minBedrooms,
        notificationsEnabled = notificationsEnabled == true
    )

    private companion object {
        val BACKEND_PROPERTY_TYPES = PropertyType.entries.toSet() - PropertyType.VILLA
    }
}
