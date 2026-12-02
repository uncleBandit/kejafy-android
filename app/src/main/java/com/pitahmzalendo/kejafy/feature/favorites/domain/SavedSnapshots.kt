package com.pitahmzalendo.kejafy.feature.favorites.domain

import com.pitahmzalendo.kejafy.feature.favorites.domain.repository.SavedListing
import com.pitahmzalendo.kejafy.feature.listings.domain.model.ListingType
import com.pitahmzalendo.kejafy.feature.listings.domain.model.PropertyListing
import com.pitahmzalendo.kejafy.feature.listings.domain.model.PropertyMedia
import com.pitahmzalendo.kejafy.feature.listings.domain.model.PropertyReel
import com.pitahmzalendo.kejafy.ui.components.formatPrice

// What Saved remembers about a listing. Locked listings keep no title/price,
// the same as the feed shows them.

fun PropertyReel.toSaved() = SavedListing(
    listingId = propertyId,
    title = title,
    neighbourhood = neighbourhood,
    priceLabel = price?.let { formatPrice(it) + if (listingType == ListingType.RENT) "/mo" else "" },
    thumbnailUrl = thumbnailUrl,
    isLocked = isLocked
)

fun PropertyListing.toSaved() = SavedListing(
    listingId = id,
    title = title.takeUnless { isLocked },
    neighbourhood = location.neighbourhood,
    priceLabel = if (isLocked) null else formatPrice(price) + if (listingType == ListingType.RENT) "/mo" else "",
    thumbnailUrl = media.filterIsInstance<PropertyMedia.Video>().firstOrNull()?.thumbnailUrl,
    isLocked = isLocked
)
