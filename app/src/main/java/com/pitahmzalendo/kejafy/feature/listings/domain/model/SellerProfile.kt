package com.pitahmzalendo.kejafy.feature.listings.domain.model

import com.pitahmzalendo.kejafy.feature.agent.domain.model.SellerType

/** A seller's public profile. Every seller passed KejaFy's ID check to list. */
data class SellerProfile(
    val id: Long,
    /** First name only for signed-out guests. */
    val name: String,
    val avatarUrl: String?,
    val sellerType: SellerType?,
    /** e.g. "Mar 2026". */
    val memberSince: String?,
    val liveListings: Long,
    val verifiedListings: Long,
    val isLocked: Boolean
)
