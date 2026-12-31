package com.black.kcalsearch.domain.repository

import com.black.kcalsearch.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow

interface UserProfileRepository {
    fun getProfile(): Flow<UserProfile?>

    suspend fun save(profile: UserProfile)

    suspend fun refreshRecommendedDailyCalories(profile: UserProfile)
}
