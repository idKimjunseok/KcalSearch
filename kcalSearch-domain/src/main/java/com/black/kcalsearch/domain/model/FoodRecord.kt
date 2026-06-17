package com.black.kcalsearch.domain.model

data class FoodRecord(
    val id: Long,
    val mealType: MealType,
    val foodName: String,
    val calories: Int,
    val fat: Float,
    val carbohydrate: Float,
    val protein: Float,
    val year: Int,
    val month: Int,
    val day: Int,
    val imagePath: String? = null,
)
