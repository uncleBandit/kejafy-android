package com.pitahmzalendo.kejafy.feature.agent.data

import com.pitahmzalendo.kejafy.feature.agent.domain.model.StrikeReason
import com.pitahmzalendo.kejafy.feature.agent.domain.model.Strike
import com.pitahmzalendo.kejafy.feature.agent.domain.model.StandingLevel
import com.pitahmzalendo.kejafy.feature.agent.domain.model.AccountStanding
import com.pitahmzalendo.kejafy.feature.agent.data.remote.dto.SellerStandingDto
import com.pitahmzalendo.kejafy.feature.agent.data.remote.dto.AgentListingDto
import com.pitahmzalendo.kejafy.feature.agent.domain.model.AgentListing
import com.pitahmzalendo.kejafy.feature.agent.domain.model.EnvironmentRatings
import com.pitahmzalendo.kejafy.feature.agent.domain.model.ListingStatus
import com.pitahmzalendo.kejafy.feature.listings.data.mapper.toDomain
import com.pitahmzalendo.kejafy.feature.listings.data.mapper.toVerificationLevel
import com.pitahmzalendo.kejafy.feature.listings.domain.model.ListingType
import com.pitahmzalendo.kejafy.feature.listings.domain.model.Money
import com.pitahmzalendo.kejafy.feature.listings.domain.model.PropertyType

/** The backend's full listing (ListingDetailResponse), as agents and admins see it. */
fun AgentListingDto.toDomain() = AgentListing(
    id = id,
    title = title,
    description = description.orEmpty(),
    propertyType = PropertyType.entries.firstOrNull { it.name == propertyType },
    listingType = if (purpose == "FOR_SALE") ListingType.SALE else ListingType.RENT,
    price = Money(priceAmount, priceCurrency),
    bedrooms = bedrooms,
    bathrooms = bathrooms,
    neighbourhood = neighbourhood.orEmpty(),
    latitude = latitude,
    longitude = longitude,
    status = ListingStatus.entries.firstOrNull { it.name == status } ?: ListingStatus.DRAFT,
    rejectionReason = rejectionReason,
    verified = verified,
    flaggedForReview = flaggedForReview,
    viewCount = viewCount,
    likeCount = likeCount,
    commentCount = commentCount,
    videos = videos.sortedBy { it.displayOrder }.map { it.toDomain() },
    amenities = amenities.map { it.toDomain() },
    environment = environmentProfile?.let {
        EnvironmentRatings(it.noiseLevel, it.floodRiskLevel, it.roadAccessQuality, it.securityLevel, it.waterReliability, it.powerReliability)
    } ?: EnvironmentRatings(),
    agentId = agentId,
    agentName = agentName,
    agentPhone = agentPhone,
    isFeatured = featured,
    featuredUntil = featuredUntil,
    verification = verificationLevel.toVerificationLevel(verified)
)

fun SellerStandingDto.toDomain() = AccountStanding(
    sellerId = sellerId,
    level = StandingLevel.entries.firstOrNull { it.name == standing } ?: StandingLevel.GOOD,
    activeStrikes = activeStrikes,
    strikesUntilRestricted = strikesUntilRestricted,
    strikesUntilSuspended = strikesUntilSuspended,
    canSubmitListings = canSubmitListings,
    canFeatureListings = canFeatureListings,
    listingsVisible = listingsVisible,
    strikes = strikes.orEmpty().map { s ->
        Strike(
            id = s.id,
            reason = StrikeReason.entries.firstOrNull { it.name == s.reason } ?: StrikeReason.ADMIN_ISSUED,
            listingId = s.listingId,
            notes = s.notes,
            active = s.active,
            createdAt = s.createdAt,
            expiresAt = s.expiresAt,
            liftedAt = s.liftedAt,
            liftReason = s.liftReason
        )
    }
)
