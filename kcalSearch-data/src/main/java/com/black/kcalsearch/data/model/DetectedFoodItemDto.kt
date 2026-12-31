package com.black.kcalsearch.data.model

import com.google.gson.annotations.SerializedName

internal data class DetectedFoodItemDto(
    @SerializedName("foodName") val foodName: String?,
    @SerializedName("confidence") val confidence: Float?,
    @SerializedName("portionDescription") val portionDescription: String?,
    @SerializedName("caloriesKcal") val caloriesKcal: Float?,
    @SerializedName("macros") val macros: MacrosDto?,
)
