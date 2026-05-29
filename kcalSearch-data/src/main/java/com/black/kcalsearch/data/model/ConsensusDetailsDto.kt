package com.black.kcalsearch.data.model

data class ConsensusDetailsDto(
    val geminiFoodName: String?,
    val claudeFoodName: String?,
    val geminiCalories: Double?,
    val claudeCalories: Double?,
    val differencePercent: Double?,
    val resolutionStrategy: String?,
)
