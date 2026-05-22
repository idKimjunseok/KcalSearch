package com.black.kcalsearch.data.mapper

import com.black.kcalsearch.data.model.CalorieResultDto
import com.black.kcalsearch.data.model.ConsensusDetailsDto
import com.black.kcalsearch.data.model.DetectedFoodItemDto
import com.black.kcalsearch.data.model.NutritionEstimateDto
import com.black.kcalsearch.domain.model.CalorieResult
import com.black.kcalsearch.domain.model.ConsensusDetails
import com.black.kcalsearch.domain.model.DetectedFoodItem
import com.black.kcalsearch.domain.model.NutritionEstimate

fun NutritionEstimateDto.toDomain(): NutritionEstimate {
    return NutritionEstimate(
        name = name,
        amountG = amountG,
        note = note
    )
}

fun DetectedFoodItemDto.toDomain(): DetectedFoodItem {
    return DetectedFoodItem(
        foodName = foodName,
        confidence = confidence,
        portionDescription = portionDescription,
        caloriesKcal = caloriesKcal,
        macros = macros.map { it.toDomain() }
    )
}

fun ConsensusDetailsDto.toDomain(): ConsensusDetails {
    return ConsensusDetails(
        geminiFoodName = geminiFoodName,
        claudeFoodName = claudeFoodName,
        geminiCalories = geminiCalories,
        claudeCalories = claudeCalories,
        differencePercent = differencePercent,
        resolutionStrategy = resolutionStrategy
    )
}

fun CalorieResultDto.toDomain(): CalorieResult {
    return CalorieResult(
        requestId = requestId,
        analyzedAt = analyzedAt,
        imageReceived = imageReceived,
        imageSizeBytes = imageSizeBytes,
        message = message,
        consensusInfo = consensusInfo?.toDomain(),
        consensusItems = consensusItems.map { it.toDomain() },
        items = items.map { it.toDomain() },
        totalCaloriesKcal = totalCaloriesKcal,
        disclaimer = disclaimer
    )
}
