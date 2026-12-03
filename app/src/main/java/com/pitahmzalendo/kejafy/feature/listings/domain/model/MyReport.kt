package com.pitahmzalendo.kejafy.feature.listings.domain.model

enum class ReportStatus(val label: String) {
    PENDING("Under review"),
    ACTION_TAKEN("Action taken"),
    DISMISSED("Closed, no action")
}

/** A report the signed-in user filed, about a listing or a seller. */
data class MyReport(
    val id: Long,
    val isAboutSeller: Boolean,
    val listingId: Long?,
    /** The listing's title or the seller's name. */
    val subject: String,
    val reason: ReportReason,
    val details: String?,
    val status: ReportStatus,
    /** What the team wrote when closing it. */
    val resolutionNotes: String?,
    val createdAt: String?,
    val reviewedAt: String?
)
