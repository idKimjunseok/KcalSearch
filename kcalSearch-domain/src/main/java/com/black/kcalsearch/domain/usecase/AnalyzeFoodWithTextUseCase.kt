package com.black.kcalsearch.domain.usecase

import com.black.kcalsearch.domain.model.CalorieResult
import com.black.kcalsearch.domain.repository.NutritionRepository
import javax.inject.Inject

class AnalyzeFoodWithTextUseCase @Inject constructor(
    private val repository: NutritionRepository,
) {
    suspend operator fun invoke(foodName: String): CalorieResult =
        repository.analyzeFoodFromText(foodName)
}
