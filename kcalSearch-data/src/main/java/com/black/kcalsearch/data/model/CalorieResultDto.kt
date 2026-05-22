package com.black.kcalsearch.data.model

data class CalorieResultDto(
    val requestId: String,
    val analyzedAt: String,
    val imageReceived: Boolean,
    val imageSizeBytes: Int?,
    val message: String,
    val consensusInfo: ConsensusDetailsDto?,
    val consensusItems: List<ConsensusDetailsDto>,
    val items: List<DetectedFoodItemDto>,
    val totalCaloriesKcal: Double,
    val disclaimer: String
)
