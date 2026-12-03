package com.pitahmzalendo.kejafy.feature.agent.domain.model

/** A seller's account standing, from their active strikes (they expire after 12 months). */
enum class StandingLevel(val label: String, val summary: String) {
    GOOD("Good standing", "No active strikes."),
    WARNING("Warning", "1 active strike. Nothing is blocked yet."),
    RESTRICTED("Restricted", "2 active strikes. No new submissions, featuring or plan purchases."),
    SUSPENDED("Suspended", "3 or more active strikes. Listings are hidden and nothing new can go live.");
}

enum class StrikeReason(val label: String) {
    UPHELD_LISTING_REPORT("A report on one of your listings was upheld"),
    VERIFICATION_REVOKED_MISLEADING("Verification removed: the listing was misleading"),
    ADMIN_ISSUED("Issued by the KejaFy team")
}

data class Strike(
    val id: Long,
    val reason: StrikeReason,
    val listingId: Long?,
    /** Written for the seller: what happened and what to fix. */
    val notes: String?,
    val active: Boolean,
    val createdAt: String?,
    val expiresAt: String?,
    val liftedAt: String?,
    val liftReason: String?
)

data class AccountStanding(
    val sellerId: Long,
    val level: StandingLevel,
    val activeStrikes: Long,
    /** 0 once reached. */
    val strikesUntilRestricted: Int,
    val strikesUntilSuspended: Int,
    val canSubmitListings: Boolean,
    val canFeatureListings: Boolean,
    val listingsVisible: Boolean,
    /** Includes expired and lifted strikes, newest first. */
    val strikes: List<Strike>
)
