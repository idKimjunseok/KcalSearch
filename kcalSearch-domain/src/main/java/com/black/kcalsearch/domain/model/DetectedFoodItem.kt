package com.black.kcalsearch.domain.model

data class DetectedFoodItem(
    val foodName: String,
    val confidence: Float,
    val portionDescription: String,
    val caloriesKcal: Float,
    val macros: Macros,  // mapper에서 기본값 보장
)
