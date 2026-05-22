package com.black.kcalsearch.domain.model

data class CalorieResult(
    val requestId: String,
    val analyzedAt: String,
    val imageReceived: Boolean,
    val imageSizeBytes: Int?,
    val message: String,
    val consensusInfo: ConsensusDetails?,
    val consensusItems: List<ConsensusDetails>,
    val items: List<DetectedFoodItem>,
    val totalCaloriesKcal: Double,
    val disclaimer: String
)
