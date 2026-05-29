package com.black.kcalsearch.data.mapper

import com.black.kcalsearch.data.model.CalorieResultDto
import com.black.kcalsearch.data.model.ConsensusDetailsDto
import com.black.kcalsearch.data.model.DetectedFoodItemDto
import com.black.kcalsearch.data.model.MacrosDto
import com.black.kcalsearch.domain.model.CalorieResult
import com.black.kcalsearch.domain.model.ConsensusDetails
import com.black.kcalsearch.domain.model.DetectedFoodItem
import com.black.kcalsearch.domain.model.Macros

fun MacrosDto.toDomain(): Macros = Macros(
    carbohydrateG = carbohydrateG ?: 0f,
    proteinG      = proteinG      ?: 0f,
    fatG          = fatG          ?: 0f,
)

fun DetectedFoodItemDto.toDomain(): DetectedFoodItem = DetectedFoodItem(
    foodName           = foodName.orEmpty(),
    confidence         = confidence         ?: 0f,
    portionDescription = portionDescription.orEmpty(),
    caloriesKcal       = caloriesKcal       ?: 0f,
    macros             = macros?.toDomain() ?: Macros(0f, 0f, 0f),
)

fun ConsensusDetailsDto.toDomain(): ConsensusDetails = ConsensusDetails(
    geminiFoodName     = geminiFoodName.orEmpty(),
    claudeFoodName     = claudeFoodName.orEmpty(),
    geminiCalories     = geminiCalories     ?: 0.0,
    claudeCalories     = claudeCalories     ?: 0.0,
    differencePercent  = differencePercent  ?: 0.0,
    resolutionStrategy = resolutionStrategy.orEmpty(),
)

fun CalorieResultDto.toDomain(): CalorieResult = CalorieResult(
    requestId         = requestId.orEmpty(),
    analyzedAt        = analyzedAt.orEmpty(),
    imageReceived     = imageReceived     ?: false,
    imageSizeBytes    = imageSizeBytes,
    message           = message.orEmpty(),
    consensusInfo     = consensusInfo?.toDomain(),
    consensusItems    = consensusItems.orEmpty().map { it.toDomain() },
    items             = items.orEmpty().map { it.toDomain() },
    totalCaloriesKcal = totalCaloriesKcal ?: 0.0,
    disclaimer        = disclaimer.orEmpty(),
)
