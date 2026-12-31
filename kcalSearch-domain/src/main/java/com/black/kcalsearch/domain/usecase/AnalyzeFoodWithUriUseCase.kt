package com.black.kcalsearch.domain.usecase

import com.black.kcalsearch.domain.model.CalorieResult
import com.black.kcalsearch.domain.model.FoodImageSource
import com.black.kcalsearch.domain.repository.NutritionRepository
import javax.inject.Inject

class AnalyzeFoodWithUriUseCase
    @Inject
    constructor(
        private val repository: NutritionRepository,
    ) {
        suspend operator fun invoke(uriString: String): CalorieResult =
            repository.analyzeFood(FoodImageSource.FromUri(uriString))
    }
