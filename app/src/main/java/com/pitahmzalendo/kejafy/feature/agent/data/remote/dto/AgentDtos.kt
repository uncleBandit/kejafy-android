package com.pitahmzalendo.kejafy.feature.agent.data.remote.dto

import com.pitahmzalendo.kejafy.feature.listings.data.remote.dto.EnvironmentProfileDto
import com.pitahmzalendo.kejafy.feature.listings.data.remote.dto.ListingAmenityDto
import com.pitahmzalendo.kejafy.feature.listings.data.remote.dto.ListingVideoDto
import java.math.BigDecimal

data class CreateUploadRequestDto(val purpose: String, val contentType: String, val sizeBytes: Long)

data class UploadDto(
    val uploadUrl: String,
    val method: String,
    val headers: Map<String, String>,
    val fileUrl: String
)

data class AgentApplicationRequestDto(
    val sellerType: String,
    val idNumber: String,
    val idDocumentFrontUrl: String,
    val idDocumentBackUrl: String?,
    val selfieUrl: String?
)

data class AgentApplicationDto(
    val id: Long,
    val applicantName: String?,
    val sellerType: String? = null,
    val idNumber: String?,
    val idDocumentFrontUrl: String?,
    val idDocumentBackUrl: String?,
    val selfieUrl: String?,
    val status: String,
    val rejectionReason: String?,
    val submittedAt: String?,
    val reviewedAt: String?
)

/** Body for both create (all required) and update (only non-null fields change). */
data class ListingFieldsDto(
    val title: String?,
    val description: String?,
    val propertyType: String?,
    val purpose: String?,
    val priceAmount: BigDecimal?,
    val bedrooms: Int?,
    val bathrooms: Int?,
    val neighbourhood: String?,
    val latitude: Double?,
    val longitude: Double?
)

data class AddVideoRequestDto(val videoUrl: String, val thumbnailUrl: String?, val durationSeconds: Int?)

data class AddAmenityRequestDto(val type: String, val name: String, val distanceKm: BigDecimal, val walkingMinutes: Int?)

data class EnvironmentRequestDto(
    val noiseLevel: Int?,
    val floodRiskLevel: Int?,
    val roadAccessQuality: Int?,
    val securityLevel: Int?,
    val waterReliability: Int?,
    val powerReliability: Int?
)

data class AgentListingDto(
    val id: Long,
    /** The seller's user id. */
    val agentId: Long? = null,
    val agentName: String?,
    val agentPhone: String?,
    val title: String,
    val description: String?,
    val propertyType: String,
    val purpose: String,
    val priceAmount: BigDecimal,
    val priceCurrency: String,
    val bedrooms: Int?,
    val bathrooms: Int?,
    val neighbourhood: String?,
    val latitude: Double?,
    val longitude: Double?,
    val status: String,
    val rejectionReason: String?,
    val verified: Boolean,
    val verificationLevel: String? = null,
    val flaggedForReview: Boolean,
    val viewCount: Long,
    val likeCount: Long,
    val commentCount: Long,
    val videos: List<ListingVideoDto>,
    val amenities: List<ListingAmenityDto>,
    val environmentProfile: EnvironmentProfileDto?,
    val featured: Boolean = false,
    /** Local date-time, e.g. 2027-01-09T14:03:00. */
    val featuredUntil: String? = null,
    val updatedAt: String?
)

data class StrikeDto(
    val id: Long,
    val reason: String?,
    val listingId: Long?,
    val reportId: Long?,
    val notes: String?,
    val active: Boolean,
    val createdAt: String?,
    val expiresAt: String?,
    val liftedAt: String?,
    val liftReason: String?
)

data class SellerStandingDto(
    val sellerId: Long,
    val standing: String?,
    val activeStrikes: Long,
    val strikesUntilRestricted: Int,
    val strikesUntilSuspended: Int,
    val canSubmitListings: Boolean = true,
    val canFeatureListings: Boolean = true,
    val listingsVisible: Boolean = true,
    val strikes: List<StrikeDto>?
)
