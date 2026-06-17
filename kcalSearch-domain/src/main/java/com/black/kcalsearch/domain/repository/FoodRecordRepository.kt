package com.black.kcalsearch.domain.repository

import com.black.kcalsearch.domain.model.DetectedFoodItem
import com.black.kcalsearch.domain.model.FoodRecord
import com.black.kcalsearch.domain.model.MealType
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface FoodRecordRepository {
    suspend fun save(
        items: List<DetectedFoodItem>,
        mealType: MealType,
        year: Int,
        month: Int,
        day: Int,
        imageUri: String? = null,
    )

    fun getByDate(
        year: Int,
        month: Int,
        day: Int,
    ): Flow<List<FoodRecord>>

    fun getByDateRange(
        start: LocalDate,
        end: LocalDate,
    ): Flow<List<FoodRecord>>
}
