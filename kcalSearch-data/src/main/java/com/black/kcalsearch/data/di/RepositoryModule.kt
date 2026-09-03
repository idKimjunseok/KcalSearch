package com.black.kcalsearch.data.di

import com.black.kcalsearch.data.repository.FeedbackRepositoryImpl
import com.black.kcalsearch.data.repository.FoodRecordRepositoryImpl
import com.black.kcalsearch.data.repository.NutritionRepositoryImpl
import com.black.kcalsearch.data.repository.OnboardingRepositoryImpl
import com.black.kcalsearch.data.repository.UserProfileRepositoryImpl
import com.black.kcalsearch.domain.repository.FeedbackRepository
import com.black.kcalsearch.domain.repository.FoodRecordRepository
import com.black.kcalsearch.domain.repository.NutritionRepository
import com.black.kcalsearch.domain.repository.OnboardingRepository
import com.black.kcalsearch.domain.repository.UserProfileRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    internal abstract fun bindNutritionRepository(
        impl: NutritionRepositoryImpl,
    ): NutritionRepository

    @Binds
    @Singleton
    internal abstract fun bindFoodRecordRepository(
        impl: FoodRecordRepositoryImpl,
    ): FoodRecordRepository

    @Binds
    @Singleton
    internal abstract fun bindUserProfileRepository(
        impl: UserProfileRepositoryImpl,
    ): UserProfileRepository

    @Binds
    @Singleton
    internal abstract fun bindFeedbackRepository(
        impl: FeedbackRepositoryImpl,
    ): FeedbackRepository

    @Binds
    @Singleton
    internal abstract fun bindOnboardingRepository(
        impl: OnboardingRepositoryImpl,
    ): OnboardingRepository
}
