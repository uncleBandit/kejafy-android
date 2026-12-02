package com.pitahmzalendo.kejafy.feature.admin.data

import com.pitahmzalendo.kejafy.feature.admin.data.remote.AdminApi
import com.pitahmzalendo.kejafy.feature.admin.data.remote.ReasonDto
import com.pitahmzalendo.kejafy.feature.admin.data.remote.ReportDto
import com.pitahmzalendo.kejafy.feature.admin.data.remote.ReviewReportDto
import com.pitahmzalendo.kejafy.feature.admin.domain.AdminQueues
import com.pitahmzalendo.kejafy.feature.admin.domain.AdminRepository
import com.pitahmzalendo.kejafy.feature.admin.domain.ApplicationForReview
import com.pitahmzalendo.kejafy.feature.admin.domain.Report
import com.pitahmzalendo.kejafy.feature.listings.domain.model.ReportReason
import com.pitahmzalendo.kejafy.feature.agent.data.toDomain
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

class AdminRepositoryImpl(private val api: AdminApi) : AdminRepository {

    override suspend fun loadQueues(): Result<AdminQueues> = runCatching {
        coroutineScope {
            val applications = async { api.getPendingApplications().items }
            val listings = async { api.getPendingListings().items }
            val reports = async { api.getPendingReports().items }
            val flagged = async { api.getFlaggedListings().items }
            AdminQueues(
                applications = applications.await().map {
                    ApplicationForReview(
                        id = it.id,
                        applicantName = it.applicantName ?: "Applicant #${it.id}",
                        idNumber = it.idNumber.orEmpty(),
                        idFrontRef = it.idDocumentFrontUrl,
                        idBackRef = it.idDocumentBackUrl,
                        selfieRef = it.selfieUrl,
                        submittedAt = it.submittedAt
                    )
                },
                listings = listings.await().map { it.toDomain() },
                reports = reports.await().map { it.toDomain() },
                flaggedListings = flagged.await().map { it.toDomain() }
            )
        }
    }

    override suspend fun approveApplication(id: Long) = runCatching { api.approveApplication(id); Unit }

    override suspend fun rejectApplication(id: Long, reason: String) = runCatching { api.rejectApplication(id, ReasonDto(reason)); Unit }

    override suspend fun approveListing(id: Long) = runCatching { api.approveListing(id); Unit }

    override suspend fun rejectListing(id: Long, reason: String) = runCatching { api.rejectListing(id, ReasonDto(reason)); Unit }

    override suspend fun resolveReport(id: Long, actionTaken: Boolean, notes: String?, takeDownListing: Boolean) = runCatching {
        api.reviewReport(id, ReviewReportDto(if (actionTaken) "ACTION_TAKEN" else "DISMISSED", notes, takeDownListing && actionTaken))
        Unit
    }

    private fun ReportDto.toDomain() = Report(
        id = id,
        aboutListing = targetType == "LISTING",
        listingId = reportedListingId,
        targetName = reportedListingTitle ?: reportedAgentName ?: "Unknown",
        reporterName = reporterName ?: "Someone",
        reason = ReportReason.entries.firstOrNull { it.name == reason } ?: ReportReason.OTHER,
        details = details,
        createdAt = createdAt
    )
}
