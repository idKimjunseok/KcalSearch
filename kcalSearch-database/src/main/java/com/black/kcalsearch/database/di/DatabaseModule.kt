package com.black.kcalsearch.database.di

import android.content.Context
import androidx.room.Room
import com.black.kcalsearch.database.KcalDatabase
import com.black.kcalsearch.database.dao.FoodRecordDao
import com.black.kcalsearch.database.dao.UserProfileDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideKcalDatabase(
        @ApplicationContext context: Context,
    ): KcalDatabase = Room.databaseBuilder(
        context,
        KcalDatabase::class.java,
        KcalDatabase.DATABASE_NAME,
    )
        .fallbackToDestructiveMigration() // 개발 단계: 스키마 변경 시 DB 재생성
        .build()

    @Provides
    @Singleton
    fun provideFoodRecordDao(db: KcalDatabase): FoodRecordDao =
        db.foodRecordDao()

    @Provides
    @Singleton
    fun provideUserProfileDao(db: KcalDatabase): UserProfileDao =
        db.userProfileDao()
}
