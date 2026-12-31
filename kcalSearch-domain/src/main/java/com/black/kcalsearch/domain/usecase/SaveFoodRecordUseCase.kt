package com.black.kcalsearch.domain.usecase

import com.black.kcalsearch.domain.model.DetectedFoodItem
import com.black.kcalsearch.domain.model.MealType
import com.black.kcalsearch.domain.repository.FoodRecordRepository
import javax.inject.Inject

class SaveFoodRecordUseCase @Inject constructor(
    private val repository: FoodRecordRepository,
) {
    suspend operator fun invoke(
        items: List<DetectedFoodItem>,
        mealType: MealType,
        year: Int,
        month: Int,
        day: Int,
        imageUri: String? = null,
        replaceExisting: Boolean = false,
    ) = repository.save(items, mealType, year, month, day, imageUri, replaceExisting)
}
