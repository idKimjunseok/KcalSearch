package com.black.kcalsearch.domain.model

data class CalorieResult(
    val requestId: String,
    val analyzedAt: String,
    val imageReceived: Boolean,
    val imageSizeBytes: Int?,
    val message: String,
    val consensusInfo: ConsensusDetails?,
    val consensusItems: List<ConsensusDetails>,  // mapper에서 emptyList() 보장
    val items: List<DetectedFoodItem>,            // mapper에서 emptyList() 보장
    val totalCaloriesKcal: Double,
    val disclaimer: String,
)
