package com.pitahmzalendo.kejafy.feature.agent.data.repository

import android.net.Uri
import com.pitahmzalendo.kejafy.feature.agent.data.MediaUploader
import com.pitahmzalendo.kejafy.feature.agent.data.remote.AgentApi
import com.pitahmzalendo.kejafy.feature.agent.data.remote.dto.AddAmenityRequestDto
import com.pitahmzalendo.kejafy.feature.agent.data.remote.dto.AddVideoRequestDto
import com.pitahmzalendo.kejafy.feature.agent.data.remote.dto.AgentApplicationDto
import com.pitahmzalendo.kejafy.feature.agent.data.remote.dto.AgentApplicationRequestDto
import com.pitahmzalendo.kejafy.feature.agent.data.remote.dto.AgentListingDto
import com.pitahmzalendo.kejafy.feature.agent.data.remote.dto.EnvironmentRequestDto
import com.pitahmzalendo.kejafy.feature.agent.data.remote.dto.ListingFieldsDto
import com.pitahmzalendo.kejafy.feature.agent.domain.model.AgentApplication
import com.pitahmzalendo.kejafy.feature.agent.domain.model.AgentListing
import com.pitahmzalendo.kejafy.feature.agent.domain.model.ApplicationStatus
import com.pitahmzalendo.kejafy.feature.agent.domain.model.EnvironmentRatings
import com.pitahmzalendo.kejafy.feature.agent.domain.model.ListingFields
import com.pitahmzalendo.kejafy.feature.agent.domain.model.ListingStatus
import com.pitahmzalendo.kejafy.feature.agent.domain.model.NearbyPlaceType
import com.pitahmzalendo.kejafy.feature.agent.domain.model.UploadPurpose
import com.pitahmzalendo.kejafy.feature.agent.domain.repository.AgentRepository
import com.pitahmzalendo.kejafy.feature.listings.data.mapper.toDomain
import com.pitahmzalendo.kejafy.feature.listings.domain.model.ListingType
import com.pitahmzalendo.kejafy.feature.listings.domain.model.Money
import com.pitahmzalendo.kejafy.feature.listings.domain.model.PropertyType
import retrofit2.HttpException
import java.math.BigDecimal

class AgentRepositoryImpl(
    private val api: AgentApi,
    private val uploader: MediaUploader
) : AgentRepository {

    override suspend fun getMyApplication(): Result<AgentApplication?> = runCatching {
        try {
            api.getMyApplication().toDomain()
        } catch (e: HttpException) {
            if (e.code() == 404) null else throw e
        }
    }

    override suspend fun apply(idNumber: String, idFrontRef: String, idBackRef: String?, selfieRef: String?) = runCatching {
        api.apply(AgentApplicationRequestDto(idNumber, idFrontRef, idBackRef, selfieRef)).toDomain()
    }

    override suspend fun getMyListings() = runCatching { api.getMyListings().items.map { it.toDomain() } }

    override suspend fun getListing(id: Long) = runCatching { api.getListing(id).toDomain() }

    override suspend fun createListing(fields: ListingFields) = runCatching { api.createListing(fields.toDto()).toDomain() }

    override suspend fun updateListing(id: Long, fields: ListingFields) = runCatching { api.updateListing(id, fields.toDto()).toDomain() }

    override suspend fun addVideo(id: Long, videoUrl: String, thumbnailUrl: String?, durationSeconds: Int?) = runCatching {
        api.addVideo(id, AddVideoRequestDto(videoUrl, thumbnailUrl, durationSeconds?.takeIf { it > 0 })).toDomain()
    }

    override suspend fun addNearbyPlace(id: Long, type: NearbyPlaceType, name: String, distanceKm: Double, walkingMinutes: Int?) = runCatching {
        api.addAmenity(id, AddAmenityRequestDto(type.name, name, BigDecimal.valueOf(distanceKm), walkingMinutes)).toDomain()
    }

    override suspend fun removeNearbyPlace(id: Long, amenityId: Long) = runCatching { api.removeAmenity(id, amenityId).toDomain() }

    override suspend fun updateEnvironment(id: Long, ratings: EnvironmentRatings) = runCatching {
        api.updateEnvironment(
            id,
            EnvironmentRequestDto(ratings.noise, ratings.floodRisk, ratings.roadAccess, ratings.security, ratings.water, ratings.power)
        ).toDomain()
    }

    override suspend fun submit(id: Long) = runCatching { api.submit(id).toDomain() }

    override suspend fun archive(id: Long) = runCatching { api.archive(id).toDomain() }

    override suspend fun upload(purpose: UploadPurpose, uri: Uri, onProgress: (Float) -> Unit) =
        runCatching { uploader.upload(purpose, uri, onProgress) }

    override suspend fun upload(purpose: UploadPurpose, bytes: ByteArray, contentType: String) =
        runCatching { uploader.upload(purpose, bytes, contentType) }

    private fun AgentApplicationDto.toDomain() = AgentApplication(
        id = id,
        status = ApplicationStatus.entries.firstOrNull { it.name == status } ?: ApplicationStatus.PENDING,
        rejectionReason = rejectionReason
    )

    private fun ListingFields.toDto() = ListingFieldsDto(
        title = title.trim(),
        description = description.trim(),
        propertyType = propertyType.name,
        purpose = "FOR_${listingType.name}",
        priceAmount = BigDecimal.valueOf(price),
        bedrooms = bedrooms,
        bathrooms = bathrooms,
        neighbourhood = neighbourhood.trim(),
        latitude = latitude,
        longitude = longitude
    )

    private fun AgentListingDto.toDomain() = AgentListing(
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
        } ?: EnvironmentRatings()
    )
}
