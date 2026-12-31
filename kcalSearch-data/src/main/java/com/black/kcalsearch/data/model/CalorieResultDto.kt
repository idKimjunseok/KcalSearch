package com.black.kcalsearch.data.model

import com.google.gson.annotations.SerializedName

internal data class CalorieResultDto(
    @SerializedName("requestId") val requestId: String?,
    @SerializedName("analyzedAt") val analyzedAt: String?,
    @SerializedName("imageReceived") val imageReceived: Boolean?,
    @SerializedName("imageSizeBytes") val imageSizeBytes: Int?,
    @SerializedName("message") val message: String?,
    // items → geminiItems / claudeItems 로 분리됨
    @SerializedName("geminiItems") val geminiItems: List<DetectedFoodItemDto>?,
    @SerializedName("claudeItems") val claudeItems: List<DetectedFoodItemDto>?,
    @SerializedName("geminiTotalCaloriesKcal") val geminiTotalCaloriesKcal: Double?,
    @SerializedName("claudeTotalCaloriesKcal") val claudeTotalCaloriesKcal: Double?,
    @SerializedName("disclaimer") val disclaimer: String?,
)
