package com.black.kcalsearch.domain.usecase

import com.black.kcalsearch.domain.model.CalorieResult
import com.black.kcalsearch.domain.model.FoodImageSource
import com.black.kcalsearch.domain.repository.NutritionRepository
import javax.inject.Inject

class AnalyzeFoodWithBitmapUseCase
    @Inject
    constructor(
        private val repository: NutritionRepository,
    ) {
        suspend operator fun invoke(bytes: ByteArray): CalorieResult =
            repository.analyzeFood(FoodImageSource.FromBitmap(bytes))
    }
