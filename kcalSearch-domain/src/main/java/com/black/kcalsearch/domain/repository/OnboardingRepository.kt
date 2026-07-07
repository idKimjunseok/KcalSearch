package com.black.kcalsearch.domain.repository

import kotlinx.coroutines.flow.Flow

interface OnboardingRepository {
    fun hasSeenOnboarding(): Flow<Boolean>
    suspend fun markOnboardingSeen()
}
