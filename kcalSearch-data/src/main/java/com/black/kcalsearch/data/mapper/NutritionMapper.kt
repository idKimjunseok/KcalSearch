package com.black.kcalsearch.data.mapper

import com.black.kcalsearch.data.model.CalorieResultDto
import com.black.kcalsearch.data.model.DetectedFoodItemDto
import com.black.kcalsearch.data.model.MacrosDto
import com.black.kcalsearch.domain.model.CalorieResult
import com.black.kcalsearch.domain.model.DetectedFoodItem
import com.black.kcalsearch.domain.model.Macros

internal fun MacrosDto.toDomain(): Macros = Macros(
    carbohydrateG = carbohydrateG ?: 0f,
    proteinG      = proteinG      ?: 0f,
    fatG          = fatG          ?: 0f,
)

internal fun DetectedFoodItemDto.toDomain(): DetectedFoodItem = DetectedFoodItem(
    foodName           = foodName.orEmpty(),
    confidence         = confidence         ?: 0f,
    portionDescription = portionDescription.orEmpty(),
    caloriesKcal       = caloriesKcal       ?: 0f,
    macros             = macros?.toDomain() ?: Macros(0f, 0f, 0f),
)

internal fun CalorieResultDto.toDomain(): CalorieResult = CalorieResult(
    requestId                = requestId.orEmpty(),
    analyzedAt               = analyzedAt.orEmpty(),
    imageReceived            = imageReceived            ?: false,
    imageSizeBytes           = imageSizeBytes,
    message                  = message.orEmpty(),
    geminiItems              = geminiItems.orEmpty().map { it.toDomain() },
    claudeItems              = claudeItems.orEmpty().map { it.toDomain() },
    geminiTotalCaloriesKcal  = geminiTotalCaloriesKcal  ?: 0.0,
    claudeTotalCaloriesKcal  = claudeTotalCaloriesKcal  ?: 0.0,
    disclaimer               = disclaimer.orEmpty(),
)
