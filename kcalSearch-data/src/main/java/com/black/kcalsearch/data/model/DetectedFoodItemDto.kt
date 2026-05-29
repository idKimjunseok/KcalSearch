package com.black.kcalsearch.data.model

data class DetectedFoodItemDto(
    val foodName: String?,
    val confidence: Float?,
    val portionDescription: String?,
    val caloriesKcal: Float?,
    // Gson이 null을 삽입할 수 있으므로 nullable 선언
    val macros: MacrosDto?,
)
