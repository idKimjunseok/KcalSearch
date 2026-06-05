package com.black.kcalsearch.data.model

data class CalorieResultDto(
    val requestId: String?,
    val analyzedAt: String?,
    val imageReceived: Boolean?,
    val imageSizeBytes: Int?,
    val message: String?,
    // items → geminiItems / claudeItems 로 분리됨
    val geminiItems: List<DetectedFoodItemDto>?,
    val claudeItems: List<DetectedFoodItemDto>?,
    val geminiTotalCaloriesKcal: Double?,
    val claudeTotalCaloriesKcal: Double?,
    val disclaimer: String?,
)
