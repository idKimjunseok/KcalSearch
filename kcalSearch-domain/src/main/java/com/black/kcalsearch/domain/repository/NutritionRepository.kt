package com.black.kcalsearch.domain.repository

import com.black.kcalsearch.domain.model.CalorieResult
import com.black.kcalsearch.domain.model.FoodImageSource

interface NutritionRepository {
    suspend fun analyzeFood(source: FoodImageSource): CalorieResult

    suspend fun analyzeFoodFromText(foodName: String): CalorieResult
}
