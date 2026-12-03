package com.pitahmzalendo.kejafy.feature.admin.domain

import com.pitahmzalendo.kejafy.feature.agent.domain.model.AccountStanding
import com.pitahmzalendo.kejafy.feature.listings.domain.model.VerificationLevel
import com.pitahmzalendo.kejafy.feature.agent.domain.model.EnvironmentRatings
import com.pitahmzalendo.kejafy.feature.agent.domain.model.AgentListing
import com.pitahmzalendo.kejafy.feature.agent.domain.model.SellerType
import com.pitahmzalendo.kejafy.feature.profile.domain.FeaturedPackage
import com.pitahmzalendo.kejafy.feature.profile.domain.PlanOption
import com.pitahmzalendo.kejafy.feature.listings.domain.model.ReportReason

data class ApplicationForReview(
    val id: Long,
    val applicantName: String,
    val sellerType: SellerType,
    val idNumber: String,
    /** private:// references; open them with the admin image loader. */
    val idFrontRef: String?,
    val idBackRef: String?,
    val selfieRef: String?,
    val submittedAt: String?
)

data class Report(
    val id: Long,
    val aboutListing: Boolean,
    val listingId: Long?,
    val targetName: String,
    val reporterName: String,
    /** Set on reports about a seller. */
    val agentId: Long? = null,
    val reason: ReportReason,
    val details: String?,
    val createdAt: String?
)

/** The launch free period and the free tier, platform-wide. */
data class BillingSettings(
    val freePeriodActive: Boolean,
    /** ISO-8601 instant; null when there's no free period. */
    val freePeriodEndsAt: String?,
    val freeListingLimit: Int,
    val currency: String
)

data class Billing(
    val settings: BillingSettings,
    /** Every plan, including ones no longer on sale. */
    val plans: List<PlanOption>,
    val packages: List<FeaturedPackage>
)

data class AdminQueues(
    val applications: List<ApplicationForReview>,
    val listings: List<AgentListing>,
    val reports: List<Report>,
    val flaggedListings: List<AgentListing>
)

interface AdminRepository {
    suspend fun loadQueues(): Result<AdminQueues>
    suspend fun approveApplication(id: Long): Result<Unit>
    suspend fun rejectApplication(id: Long, reason: String): Result<Unit>
    suspend fun approveListing(id: Long): Result<Unit>
    suspend fun rejectListing(id: Long, reason: String): Result<Unit>
    /** [actionTaken] false dismisses the report. */
    suspend fun resolveReport(id: Long, actionTaken: Boolean, notes: String?, takeDownListing: Boolean): Result<Unit>

    suspend fun loadBilling(): Result<Billing>
    /** [freePeriodEndsAt] null ends the free period now. */
    suspend fun updateBillingSettings(freePeriodEndsAt: String?, freeListingLimit: Int): Result<BillingSettings>
    /** Creates the plan when [isNew], otherwise replaces the one with [PlanOption.code]. */
    suspend fun savePlan(plan: PlanOption, isNew: Boolean): Result<PlanOption>
    suspend fun savePackage(pkg: FeaturedPackage, isNew: Boolean): Result<FeaturedPackage>
    suspend fun featureListing(listingId: Long, days: Int): Result<Unit>
    suspend fun unfeatureListing(listingId: Long): Result<Unit>

    /** [documents] are private references from VERIFICATION_EVIDENCE uploads. */
    suspend fun verifyListing(
        listingId: Long,
        level: VerificationLevel,
        evidence: Set<VerificationEvidence>,
        documents: List<String>,
        notes: String?
    ): Result<AgentListing>
    /** [misleading] = the listing misrepresented the property; the seller gets a strike. */
    suspend fun revokeVerification(listingId: Long, reason: String, misleading: Boolean): Result<AgentListing>
    suspend fun getSellerStanding(sellerId: Long): Result<AccountStanding>
    suspend fun issueStrike(sellerId: Long, notes: String): Result<AccountStanding>
    suspend fun liftStrike(strikeId: Long, reason: String): Result<AccountStanding>
    suspend fun verificationHistory(listingId: Long): Result<List<VerificationEvent>>
    suspend fun archiveListing(listingId: Long): Result<AgentListing>
    suspend fun setEnvironmentProfile(listingId: Long, ratings: EnvironmentRatings): Result<AgentListing>
    /** A short-lived web link for a private file (KYC, verification evidence). */
    suspend fun privateFileUrl(reference: String): Result<String>
}

/** What a verification decision was based on. */
enum class VerificationEvidence(val label: String) {
    OWNERSHIP_DOCUMENT("Ownership document (title deed, lease…)"),
    AGENT_AUTHORITY("Owner's written authority for the agent"),
    SITE_VISIT("Site visit by KejaFy"),
    MEDIA_MATCHES_PROPERTY("Video matches the property"),
    OWNER_CONTACT_CONFIRMED("Owner contacted and confirmed"),
    OTHER("Other (explain in notes)")
}

data class VerificationEvent(
    val id: Long,
    val revoked: Boolean,
    val level: VerificationLevel?,
    val evidence: List<VerificationEvidence>,
    val documents: List<String>,
    val notes: String?,
    val reviewerName: String,
    val createdAt: String?
)
