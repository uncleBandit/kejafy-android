package com.pitahmzalendo.kejafy.feature.listings.domain.usecase

import com.pitahmzalendo.kejafy.feature.listings.domain.model.ListingComment
import com.pitahmzalendo.kejafy.feature.listings.domain.repository.ListingRepository

class GetListingCommentsUseCase(private val repository: ListingRepository) {
    suspend operator fun invoke(listingId: Long): Result<List<ListingComment>> = repository.getComments(listingId)
}
