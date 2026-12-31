package com.black.kcalsearch.domain.model

data class CalorieResult(
    val requestId: String,
    val analyzedAt: String,
    val imageReceived: Boolean,
    val imageSizeBytes: Int?,
    val message: String,
    val geminiItems: List<DetectedFoodItem>,
    val claudeItems: List<DetectedFoodItem>,
    val geminiTotalCaloriesKcal: Double,
    val claudeTotalCaloriesKcal: Double,
    val disclaimer: String,
)
