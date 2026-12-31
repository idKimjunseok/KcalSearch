package com.black.kcalsearch.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.black.kcalsearch.database.entity.FoodRecordEntity
import com.black.kcalsearch.database.entity.MealType
import kotlinx.coroutines.flow.Flow

@Dao
interface FoodRecordDao {
    // ── 삽입 / 수정 / 삭제 ────────────────────────────────────────────────────

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: FoodRecordEntity): Long

    @Insert
    suspend fun insertAll(records: List<FoodRecordEntity>)

    @Update
    suspend fun update(record: FoodRecordEntity): Int

    @Delete
    suspend fun delete(record: FoodRecordEntity): Int

    @Query("DELETE FROM food_record WHERE id = :id")
    suspend fun deleteById(id: Long): Int

    @Query(
        """
        SELECT * FROM food_record
        WHERE year = :year AND month = :month AND day = :day AND meal_type = :mealType
        """,
    )
    suspend fun getMealRecords(
        year: Int,
        month: Int,
        day: Int,
        mealType: MealType,
    ): List<FoodRecordEntity>

    @Delete
    suspend fun deleteAll(records: List<FoodRecordEntity>)

    /** 해당 날짜·끼니의 기존 기록을 [records]로 교체하고, 삭제된 기록을 반환한다. */
    @Transaction
    suspend fun replaceMeal(
        year: Int,
        month: Int,
        day: Int,
        mealType: MealType,
        records: List<FoodRecordEntity>,
    ): List<FoodRecordEntity> {
        val replaced = getMealRecords(year, month, day, mealType)
        deleteAll(replaced)
        insertAll(records)
        return replaced
    }

    // ── 날짜별 조회 ──────────────────────────────────────────────────────────

    /** 특정 날짜(년/월/일)의 모든 식단 기록 — Flow로 실시간 관찰 */
    @Query(
        """
        SELECT * FROM food_record
        WHERE year = :year AND month = :month AND day = :day
        ORDER BY meal_type ASC
        """,
    )
    fun getRecordsByDate(
        year: Int,
        month: Int,
        day: Int,
    ): Flow<List<FoodRecordEntity>>

    /** 특정 월의 모든 식단 기록 */
    @Query(
        """
        SELECT * FROM food_record
        WHERE year = :year AND month = :month
        ORDER BY day ASC, meal_type ASC
        """,
    )
    fun getRecordsByMonth(
        year: Int,
        month: Int,
    ): Flow<List<FoodRecordEntity>>

    /** 특정 날짜의 총 칼로리 합계 */
    @Query(
        """
        SELECT COALESCE(SUM(calories), 0) FROM food_record
        WHERE year = :year AND month = :month AND day = :day
        """,
    )
    fun getTotalCaloriesByDate(
        year: Int,
        month: Int,
        day: Int,
    ): Flow<Int>

    /** 특정 날짜의 영양소 합계 (지방/탄수화물/단백질) */
    @Query(
        """
        SELECT * FROM food_record
        WHERE year = :year AND month = :month AND day = :day
        """,
    )
    fun getNutrientsByDate(
        year: Int,
        month: Int,
        day: Int,
    ): Flow<List<FoodRecordEntity>>

    /**
     * 날짜 범위 조회 (월 경계 포함).
     * yyyyMMdd 정수 비교: 20250527 ~ 20250602
     */
    @Query(
        """
        SELECT * FROM food_record
        WHERE (year * 10000 + month * 100 + day) BETWEEN :startInt AND :endInt
        ORDER BY (year * 10000 + month * 100 + day) ASC, meal_type ASC
        """,
    )
    fun getRecordsByDateRange(
        startInt: Int,
        endInt: Int,
    ): Flow<List<FoodRecordEntity>>

    // ── 전체 조회 ─────────────────────────────────────────────────────────────

    @Query("SELECT * FROM food_record ORDER BY year DESC, month DESC, day DESC")
    fun getAllRecords(): Flow<List<FoodRecordEntity>>
}
