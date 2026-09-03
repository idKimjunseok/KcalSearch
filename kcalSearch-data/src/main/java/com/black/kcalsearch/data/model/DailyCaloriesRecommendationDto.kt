package com.black.kcalsearch.data.model

import com.google.gson.annotations.SerializedName

internal data class DailyCaloriesRecommendationDto(
    @SerializedName("dailyCaloriesKcal") val dailyCaloriesKcal: Double,
)
