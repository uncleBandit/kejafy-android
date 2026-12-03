package com.pitahmzalendo.kejafy.feature.listings.domain.model

/** How thoroughly the KejaFy team checked a listing. Earned, never bought. */
enum class VerificationLevel(val label: String, val description: String) {
    DOCUMENTS_CHECKED("Verified", "KejaFy checked the ownership documents and the video."),
    INSPECTED("Inspected", "Someone from KejaFy visited this home.")
}
