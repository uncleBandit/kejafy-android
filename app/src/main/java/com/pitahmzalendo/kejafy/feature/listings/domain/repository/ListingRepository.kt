package com.pitahmzalendo.kejafy.feature.listings.domain.repository

import com.pitahmzalendo.kejafy.feature.listings.domain.model.SellerProfile
import com.pitahmzalendo.kejafy.feature.listings.domain.model.MyReport
import com.pitahmzalendo.kejafy.feature.listings.domain.model.ListingComment
import com.pitahmzalendo.kejafy.feature.listings.domain.model.ListingFilters
import com.pitahmzalendo.kejafy.feature.listings.domain.model.PagedResult
import com.pitahmzalendo.kejafy.feature.listings.domain.model.PropertyListing
import com.pitahmzalendo.kejafy.feature.listings.domain.model.ReportReason

interface ListingRepository {

    suspend fun getListing(id: Long): Result<PropertyListing>

    suspend fun getRecommendedListings(
        cursor: String?
    ): Result<PagedResult<PropertyListing>>

    suspend fun searchListings(
        filters: ListingFilters,
        cursor: String?
    ): Result<PagedResult<PropertyListing>>

    suspend fun getComments(listingId: Long): Result<List<ListingComment>>

    suspend fun setLiked(listingId: Long, liked: Boolean): Result<Unit>

    /** [parentId] makes it a reply. Needs a member (or the listing's agent). */
    suspend fun postComment(listingId: Long, body: String, parentId: Long?): Result<ListingComment>

    suspend fun deleteComment(listingId: Long, commentId: Long): Result<Unit>

    suspend fun reportListing(listingId: Long, reason: ReportReason, details: String?): Result<Unit>

    /** [agentId] is a user id, e.g. a chat's other participant. */
    suspend fun reportAgent(agentId: Long, reason: ReportReason, details: String?): Result<Unit>

    suspend fun getMyReports(): Result<List<MyReport>>

    suspend fun getFeaturedListings(): Result<List<PropertyListing>>

    suspend fun getSeller(sellerId: Long): Result<SellerProfile>

    suspend fun getSellerListings(sellerId: Long, cursor: String?): Result<PagedResult<PropertyListing>>
}
