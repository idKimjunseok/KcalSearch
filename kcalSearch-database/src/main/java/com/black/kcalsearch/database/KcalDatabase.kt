package com.black.kcalsearch.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.black.kcalsearch.database.converter.Converters
import com.black.kcalsearch.database.dao.FoodRecordDao
import com.black.kcalsearch.database.dao.UserProfileDao
import com.black.kcalsearch.database.entity.FoodRecordEntity
import com.black.kcalsearch.database.entity.UserProfileEntity

@Database(
    entities = [
        FoodRecordEntity::class,
        UserProfileEntity::class,
    ],
    version = 3,  // v3: user_profile에 daily_calories_kcal 추가
    exportSchema = true,
)
@TypeConverters(Converters::class)
abstract class KcalDatabase : RoomDatabase() {
    abstract fun foodRecordDao(): FoodRecordDao
    abstract fun userProfileDao(): UserProfileDao

    companion object {
        const val DATABASE_NAME = "kcal_search.db"
    }
}
