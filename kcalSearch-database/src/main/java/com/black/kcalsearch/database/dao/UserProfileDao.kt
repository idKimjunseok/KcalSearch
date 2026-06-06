package com.black.kcalsearch.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.black.kcalsearch.database.entity.UserProfileEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserProfileDao {
    /**
     * 유저 프로필 저장/갱신.
     * id = 1 고정이므로 REPLACE 전략으로 항상 단일 row 유지.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(profile: UserProfileEntity): Long

    @Update
    suspend fun update(profile: UserProfileEntity): Int

    @Query("UPDATE user_profile SET daily_calories_kcal = :dailyCaloriesKcal WHERE id = 1")
    suspend fun updateDailyCaloriesKcal(dailyCaloriesKcal: Int): Int

    /** 유저 프로필 실시간 관찰 (최초 가입 전엔 null) */
    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    fun getProfile(): Flow<UserProfileEntity?>

    /** 유저 프로필 단건 조회 (suspend, 일회성) */
    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    suspend fun getProfileOnce(): UserProfileEntity?

    /** 가입 여부 확인 */
    @Query("SELECT COUNT(*) FROM user_profile WHERE id = 1")
    suspend fun isRegistered(): Int
}
