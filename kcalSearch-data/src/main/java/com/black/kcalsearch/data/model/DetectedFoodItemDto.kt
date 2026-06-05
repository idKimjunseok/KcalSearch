package com.black.kcalsearch.data.model

data class DetectedFoodItemDto(
    val foodName: String?,
    val confidence: Float?,
    val portionDescription: String?,
    val caloriesKcal: Float?,
    val macros: MacrosDto?,
)
