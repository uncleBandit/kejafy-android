package com.pitahmzalendo.kejafy.feature.agent.domain.model

import com.pitahmzalendo.kejafy.feature.listings.domain.model.Amenity
import com.pitahmzalendo.kejafy.feature.listings.domain.model.AmenityCategory
import com.pitahmzalendo.kejafy.feature.listings.domain.model.ListingType
import com.pitahmzalendo.kejafy.feature.listings.domain.model.Money
import com.pitahmzalendo.kejafy.feature.listings.domain.model.PropertyMedia
import com.pitahmzalendo.kejafy.feature.listings.domain.model.PropertyType

enum class ListingStatus {
    DRAFT, PENDING_REVIEW, PUBLISHED, REJECTED, ARCHIVED;

    /** The backend only accepts edits, new media and submission in these. */
    val isEditable: Boolean get() = this == DRAFT || this == REJECTED
}

enum class ApplicationStatus { PENDING, APPROVED, REJECTED }

/** Who a seller is. Everyone who lists goes through the same ID check. */
enum class SellerType(val label: String, val description: String) {
    AGENT("Agent", "I manage or sell homes for other people"),
    OWNER("Owner", "I'm listing a home I own"),
    DEVELOPER("Developer", "I'm selling units in a development")
}

data class AgentApplication(
    val id: Long,
    val status: ApplicationStatus,
    val rejectionReason: String?
)

/** Area scores 1–5; null = not rated. Noise and flood risk: higher is worse. */
data class EnvironmentRatings(
    val noise: Int? = null,
    val floodRisk: Int? = null,
    val roadAccess: Int? = null,
    val security: Int? = null,
    val water: Int? = null,
    val power: Int? = null
)

data class AgentListing(
    val id: Long,
    /** The seller's user id (admin views use it for standing). */
    val agentId: Long? = null,
    val title: String,
    val description: String,
    val propertyType: PropertyType?,
    val listingType: ListingType,
    val price: Money,
    val bedrooms: Int?,
    val bathrooms: Int?,
    val neighbourhood: String,
    val latitude: Double?,
    val longitude: Double?,
    val status: ListingStatus,
    val rejectionReason: String?,
    val verified: Boolean,
    val flaggedForReview: Boolean,
    val viewCount: Long,
    val likeCount: Long,
    val commentCount: Long,
    val videos: List<PropertyMedia.Video>,
    val amenities: List<Amenity>,
    val environment: EnvironmentRatings,
    /** Only filled in for admins reviewing someone else's listing. */
    val agentName: String? = null,
    val agentPhone: String? = null,
    /** Paid (or admin-granted) promotion running now; [featuredUntil] is when it ends. */
    val isFeatured: Boolean = false,
    val featuredUntil: String? = null,
    val verification: com.pitahmzalendo.kejafy.feature.listings.domain.model.VerificationLevel? = null
)

/** What the agent types into the listing form. */
data class ListingFields(
    val title: String,
    val description: String,
    val propertyType: PropertyType,
    val listingType: ListingType,
    val price: Long,
    val bedrooms: Int?,
    val bathrooms: Int?,
    val neighbourhood: String,
    val latitude: Double,
    val longitude: Double
)

/** The backend's AmenityType values an agent can pick from. */
enum class NearbyPlaceType(val label: String, val category: AmenityCategory) {
    MATATU_STAGE("Matatu stage", AmenityCategory.TRANSPORT),
    BUS_STOP("Bus stop", AmenityCategory.TRANSPORT),
    TRAIN_STATION("Train station", AmenityCategory.TRANSPORT),
    TARMAC_ROAD_ACCESS("Tarmac road", AmenityCategory.TRANSPORT),
    SUPERMARKET("Supermarket", AmenityCategory.SHOPPING),
    SHOPPING_MALL("Shopping mall", AmenityCategory.SHOPPING),
    MARKET("Market", AmenityCategory.SHOPPING),
    PRIMARY_SCHOOL("Primary school", AmenityCategory.EDUCATION),
    SECONDARY_SCHOOL("Secondary school", AmenityCategory.EDUCATION),
    UNIVERSITY("University", AmenityCategory.EDUCATION),
    HOSPITAL("Hospital", AmenityCategory.HEALTHCARE),
    CLINIC("Clinic", AmenityCategory.HEALTHCARE),
    PHARMACY("Pharmacy", AmenityCategory.HEALTHCARE),
    POLICE_STATION("Police station", AmenityCategory.SECURITY),
    GATED_ESTATE_SECURITY("Gated security", AmenityCategory.SECURITY),
    PARK("Park", AmenityCategory.RECREATION),
    GYM("Gym", AmenityCategory.RECREATION),
    BANK("Bank", AmenityCategory.FINANCIAL),
    ATM("ATM", AmenityCategory.FINANCIAL),
    RESTAURANT("Restaurant", AmenityCategory.DINING),
    PLACE_OF_WORSHIP("Place of worship", AmenityCategory.WORSHIP),
    PETROL_STATION("Petrol station", AmenityCategory.FUEL)
}

enum class UploadPurpose { LISTING_VIDEO, LISTING_PHOTO, KYC_DOCUMENT, VERIFICATION_EVIDENCE, AVATAR }
