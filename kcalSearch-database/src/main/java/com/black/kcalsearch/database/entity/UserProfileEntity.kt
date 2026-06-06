package com.black.kcalsearch.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: Long = 1L,

    @ColumnInfo(name = "nickname")
    val nickname: String,

    @ColumnInfo(name = "sns_type")
    val snsType: SnsType,

    @ColumnInfo(name = "age")
    val age: Int,

    @ColumnInfo(name = "gender")
    val gender: Gender,

    @ColumnInfo(name = "height_cm")
    val heightCm: Float? = null,

    @ColumnInfo(name = "weight_kg")
    val weightKg: Float? = null,

    @ColumnInfo(name = "daily_calories_kcal")
    val dailyCaloriesKcal: Int? = null,
)

enum class SnsType(val displayName: String) {
    NONE("일반"),
    GOOGLE("구글"),
    KAKAO("카카오"),
    APPLE("애플"),
}

enum class Gender(val displayName: String) {
    MALE("남성"),
    FEMALE("여성"),
}
