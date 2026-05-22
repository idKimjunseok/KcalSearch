package com.black.kcalsearch.domain.model

data class DetectedFoodItem(
    val foodName: String,
    val confidence: Double,
    val portionDescription: String,
    val caloriesKcal: Double,
    val macros: List<NutritionEstimate>
)
