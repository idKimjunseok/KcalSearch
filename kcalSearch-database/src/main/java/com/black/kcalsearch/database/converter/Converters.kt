package com.black.kcalsearch.database.converter

import androidx.room.TypeConverter
import com.black.kcalsearch.database.entity.DayOfWeek
import com.black.kcalsearch.database.entity.Gender
import com.black.kcalsearch.database.entity.MealType
import com.black.kcalsearch.database.entity.SnsType

/**
 * Room TypeConverters — enum ↔ String 변환.
 * DB에는 enum의 name(String)을 저장하고, 조회 시 다시 enum으로 복원.
 */
class Converters {

    // ── MealType ──────────────────────────────────────────────────────────────

    @TypeConverter
    fun mealTypeToString(value: MealType): String = value.name

    @TypeConverter
    fun stringToMealType(value: String): MealType =
        MealType.valueOf(value)

    // ── DayOfWeek ─────────────────────────────────────────────────────────────

    @TypeConverter
    fun dayOfWeekToString(value: DayOfWeek): String = value.name

    @TypeConverter
    fun stringToDayOfWeek(value: String): DayOfWeek =
        DayOfWeek.valueOf(value)

    // ── SnsType ───────────────────────────────────────────────────────────────

    @TypeConverter
    fun snsTypeToString(value: SnsType): String = value.name

    @TypeConverter
    fun stringToSnsType(value: String): SnsType =
        SnsType.valueOf(value)

    // ── Gender ────────────────────────────────────────────────────────────────

    @TypeConverter
    fun genderToString(value: Gender): String = value.name

    @TypeConverter
    fun stringToGender(value: String): Gender =
        Gender.valueOf(value)
}
