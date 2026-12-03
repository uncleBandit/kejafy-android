package com.pitahmzalendo.kejafy.feature.agent.domain.repository

import com.pitahmzalendo.kejafy.feature.agent.domain.model.AccountStanding
import android.net.Uri
import com.pitahmzalendo.kejafy.feature.agent.domain.model.AgentApplication
import com.pitahmzalendo.kejafy.feature.agent.domain.model.AgentListing
import com.pitahmzalendo.kejafy.feature.agent.domain.model.EnvironmentRatings
import com.pitahmzalendo.kejafy.feature.agent.domain.model.ListingFields
import com.pitahmzalendo.kejafy.feature.agent.domain.model.NearbyPlaceType
import com.pitahmzalendo.kejafy.feature.agent.domain.model.SellerType
import com.pitahmzalendo.kejafy.feature.agent.domain.model.UploadPurpose

interface AgentRepository {
    /** null when the user never applied. */
    suspend fun getMyApplication(): Result<AgentApplication?>
    suspend fun apply(sellerType: SellerType, idNumber: String, idFrontRef: String, idBackRef: String?, selfieRef: String?): Result<AgentApplication>

    suspend fun getMyListings(): Result<List<AgentListing>>
    suspend fun getListing(id: Long): Result<AgentListing>
    suspend fun createListing(fields: ListingFields): Result<AgentListing>
    suspend fun updateListing(id: Long, fields: ListingFields): Result<AgentListing>
    suspend fun addVideo(id: Long, videoUrl: String, thumbnailUrl: String?, durationSeconds: Int?): Result<AgentListing>
    suspend fun addNearbyPlace(id: Long, type: NearbyPlaceType, name: String, distanceKm: Double, walkingMinutes: Int?): Result<AgentListing>
    suspend fun removeNearbyPlace(id: Long, amenityId: Long): Result<AgentListing>
    suspend fun updateEnvironment(id: Long, ratings: EnvironmentRatings): Result<AgentListing>
    suspend fun submit(id: Long): Result<AgentListing>
    suspend fun archive(id: Long): Result<AgentListing>

    /** Uploads a file from the device and returns the reference to store (URL or private://…). */
    suspend fun upload(purpose: UploadPurpose, uri: Uri, onProgress: (Float) -> Unit = {}): Result<String>
    suspend fun upload(purpose: UploadPurpose, bytes: ByteArray, contentType: String): Result<String>

    suspend fun getMyStanding(): Result<AccountStanding>
}
