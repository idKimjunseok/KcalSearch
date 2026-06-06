package com.black.kcalsearch.domain.model

data class UserProfile(
    val nickname: String,
    val age: Int,
    val gender: Gender,
    val heightCm: Float?,  // 선택사항
    val weightKg: Float?,  // 선택사항
    val dailyCaloriesKcal: Int? = null,
)
