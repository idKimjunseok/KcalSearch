package com.black.kcalsearch.database.di

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.black.kcalsearch.database.KcalDatabase
import com.black.kcalsearch.database.dao.FoodRecordDao
import com.black.kcalsearch.database.dao.UserProfileDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

private val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE user_profile ADD COLUMN height_cm REAL")
        db.execSQL("ALTER TABLE user_profile ADD COLUMN weight_kg REAL")
    }
}

private val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE user_profile ADD COLUMN daily_calories_kcal INTEGER")
    }
}

private val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE food_record ADD COLUMN image_path TEXT")
    }
}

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
        .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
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
