package com.pitahmzalendo.kejafy.feature.listings.data.remote.dto

/** Each score is 1-5; null means "not assessed". */
data class EnvironmentProfileDto(
    val noiseLevel: Int?,
    val floodRiskLevel: Int?,
    val roadAccessQuality: Int?,
    val securityLevel: Int?,
    val waterReliability: Int?,
    val powerReliability: Int?,
    val source: String?,
    val assessedAt: String?
)
