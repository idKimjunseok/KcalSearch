package com.black.kcalsearch.domain.model

data class ConsensusDetails(
    val geminiFoodName: String?,
    val claudeFoodName: String?,
    val geminiCalories: Double?,
    val claudeCalories: Double?,
    val differencePercent: Double?,
    val resolutionStrategy: String,
)
