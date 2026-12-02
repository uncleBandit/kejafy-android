package com.pitahmzalendo.kejafy.feature.listings.domain.model

/** Why a listing or agent was reported; names match the backend. */
enum class ReportReason(val label: String) {
    FAKE_OR_NONEXISTENT_PROPERTY("Fake or non-existent property"),
    ALREADY_SOLD_OR_RENTED("Already sold or rented"),
    DUPLICATE_LISTING("Duplicate listing"),
    MISLEADING_PRICE_OR_DETAILS("Misleading price or details"),
    UPFRONT_PAYMENT_REQUEST("Asked for payment upfront"),
    IMPERSONATING_AGENT("Impersonating an agent"),
    OFFENSIVE_OR_ABUSIVE("Offensive or abusive"),
    OTHER("Other")
}
