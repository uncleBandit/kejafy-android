package com.pitahmzalendo.kejafy.feature.admin.data

import com.pitahmzalendo.kejafy.feature.admin.data.remote.LiftStrikeRequestDto
import com.pitahmzalendo.kejafy.feature.admin.data.remote.IssueStrikeRequestDto
import com.pitahmzalendo.kejafy.feature.admin.data.remote.VerifyListingRequestDto
import com.pitahmzalendo.kejafy.feature.admin.data.remote.RevokeVerificationRequestDto
import com.pitahmzalendo.kejafy.feature.admin.domain.VerificationEvent
import com.pitahmzalendo.kejafy.feature.admin.domain.VerificationEvidence
import com.pitahmzalendo.kejafy.feature.agent.data.remote.dto.EnvironmentRequestDto
import com.pitahmzalendo.kejafy.feature.agent.domain.model.EnvironmentRatings
import com.pitahmzalendo.kejafy.feature.listings.domain.model.VerificationLevel
import com.pitahmzalendo.kejafy.feature.admin.data.remote.FeatureDaysDto
import com.pitahmzalendo.kejafy.feature.admin.data.remote.FeaturedPackageRequestDto
import com.pitahmzalendo.kejafy.feature.admin.data.remote.SellerPlanRequestDto
import com.pitahmzalendo.kejafy.feature.admin.data.remote.SubscriptionSettingsDto
import com.pitahmzalendo.kejafy.feature.admin.data.remote.SubscriptionSettingsRequestDto
import com.pitahmzalendo.kejafy.feature.admin.domain.Billing
import com.pitahmzalendo.kejafy.feature.admin.domain.BillingSettings
import com.pitahmzalendo.kejafy.feature.profile.data.toDomain
import com.pitahmzalendo.kejafy.feature.profile.domain.FeaturedPackage
import com.pitahmzalendo.kejafy.feature.profile.domain.PlanOption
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
import com.pitahmzalendo.kejafy.feature.agent.domain.model.SellerType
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
                        // The backend treats a missing type as AGENT (applications from before seller types).
                        sellerType = SellerType.entries.firstOrNull { t -> t.name == it.sellerType } ?: SellerType.AGENT,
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
        agentId = reportedAgentId,
        reason = ReportReason.entries.firstOrNull { it.name == reason } ?: ReportReason.OTHER,
        details = details,
        createdAt = createdAt
    )

    override suspend fun loadBilling(): Result<Billing> = runCatching {
        coroutineScope {
            val settings = async { api.getSubscriptionSettings() }
            val plans = async { api.getPlans() }
            val packages = async { api.getFeaturedPackages() }
            Billing(
                settings = settings.await().toDomain(),
                plans = plans.await().map { it.toDomain() }.sortedBy { it.displayOrder },
                packages = packages.await().map { it.toDomain() }.sortedBy { it.displayOrder }
            )
        }
    }

    override suspend fun updateBillingSettings(freePeriodEndsAt: String?, freeListingLimit: Int) = runCatching {
        api.updateSubscriptionSettings(SubscriptionSettingsRequestDto(freePeriodEndsAt, freeListingLimit)).toDomain()
    }

    override suspend fun savePlan(plan: PlanOption, isNew: Boolean) = runCatching {
        val body = SellerPlanRequestDto(
            code = plan.code.takeIf { isNew },
            name = plan.name,
            description = plan.description,
            price = plan.amount,
            listingLimit = plan.listingLimit,
            unlimitedListings = plan.listingLimit == null,
            durationMonths = plan.durationMonths,
            displayOrder = plan.displayOrder,
            active = plan.isActive
        )
        (if (isNew) api.createPlan(body) else api.updatePlan(plan.code, body)).toDomain()
    }

    override suspend fun savePackage(pkg: FeaturedPackage, isNew: Boolean) = runCatching {
        val body = FeaturedPackageRequestDto(
            code = pkg.code.takeIf { isNew },
            name = pkg.name,
            description = pkg.description,
            price = pkg.amount,
            durationDays = pkg.durationDays,
            displayOrder = pkg.displayOrder,
            active = pkg.isActive
        )
        (if (isNew) api.createFeaturedPackage(body) else api.updateFeaturedPackage(pkg.code, body)).toDomain()
    }

    override suspend fun featureListing(listingId: Long, days: Int) = runCatching {
        api.featureListing(listingId, FeatureDaysDto(days))
        Unit
    }

    override suspend fun unfeatureListing(listingId: Long) = runCatching {
        api.unfeatureListing(listingId)
        Unit
    }

    override suspend fun verifyListing(
        listingId: Long,
        level: VerificationLevel,
        evidence: Set<VerificationEvidence>,
        documents: List<String>,
        notes: String?
    ) = runCatching {
        api.verifyListing(listingId, VerifyListingRequestDto(level.name, evidence.map { it.name }, documents, notes?.takeIf { it.isNotBlank() })).toDomain()
    }

    override suspend fun revokeVerification(listingId: Long, reason: String, misleading: Boolean) = runCatching {
        api.revokeVerification(listingId, RevokeVerificationRequestDto(reason, misleading)).toDomain()
    }

    override suspend fun getSellerStanding(sellerId: Long) = runCatching { api.getSellerStanding(sellerId).toDomain() }

    override suspend fun issueStrike(sellerId: Long, notes: String) = runCatching {
        api.issueStrike(sellerId, IssueStrikeRequestDto(notes)).toDomain()
    }

    override suspend fun liftStrike(strikeId: Long, reason: String) = runCatching {
        api.liftStrike(strikeId, LiftStrikeRequestDto(reason)).toDomain()
    }

    override suspend fun verificationHistory(listingId: Long) = runCatching {
        api.verificationHistory(listingId).map { e ->
            VerificationEvent(
                id = e.id,
                revoked = e.action == "REVOKED",
                level = VerificationLevel.entries.firstOrNull { it.name == e.level },
                evidence = e.evidence.orEmpty().mapNotNull { name -> VerificationEvidence.entries.firstOrNull { it.name == name } },
                documents = e.documents.orEmpty(),
                notes = e.notes,
                reviewerName = e.reviewerName ?: "System",
                createdAt = e.createdAt
            )
        }
    }

    override suspend fun archiveListing(listingId: Long) = runCatching { api.archiveListing(listingId).toDomain() }

    override suspend fun setEnvironmentProfile(listingId: Long, ratings: EnvironmentRatings) = runCatching {
        api.updateEnvironmentProfile(
            listingId,
            EnvironmentRequestDto(ratings.noise, ratings.floodRisk, ratings.roadAccess, ratings.security, ratings.water, ratings.power)
        ).toDomain()
    }

    override suspend fun privateFileUrl(reference: String) = runCatching {
        val response = api.viewPrivateFile(reference)
        response.body()?.close()
        response.errorBody()?.close()
        if (!response.isSuccessful) throw retrofit2.HttpException(response)
        // OkHttp followed the redirect; the request it ended on is the signed storage link.
        response.raw().request.url.toString()
    }

    private fun SubscriptionSettingsDto.toDomain() = BillingSettings(freePeriodActive, freePeriodEndsAt, freeListingLimit, currency)
}
