package com.pitahmzalendo.kejafy.feature.admin.domain

import com.pitahmzalendo.kejafy.feature.agent.domain.model.AgentListing
import com.pitahmzalendo.kejafy.feature.listings.domain.model.ReportReason

data class ApplicationForReview(
    val id: Long,
    val applicantName: String,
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
    val reason: ReportReason,
    val details: String?,
    val createdAt: String?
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
}
