package com.black.kcalsearch.data.model

data class CalorieResultDto(
    val requestId: String?,
    val analyzedAt: String?,
    val imageReceived: Boolean?,
    val imageSizeBytes: Int?,
    val message: String?,
    val consensusInfo: ConsensusDetailsDto?,
    // Gson은 Kotlin null-safety를 우회하므로 리스트 필드도 반드시 nullable로 선언
    val consensusItems: List<ConsensusDetailsDto>?,
    val items: List<DetectedFoodItemDto>?,
    val totalCaloriesKcal: Double?,
    val disclaimer: String?,
)
