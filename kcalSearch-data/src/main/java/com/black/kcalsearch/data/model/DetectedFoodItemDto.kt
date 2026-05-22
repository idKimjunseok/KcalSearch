package com.black.kcalsearch.data.model

data class DetectedFoodItemDto(
    val foodName: String,
    val confidence: Double,
    val portionDescription: String,
    val caloriesKcal: Double,
    val macros: List<NutritionEstimateDto>
)
