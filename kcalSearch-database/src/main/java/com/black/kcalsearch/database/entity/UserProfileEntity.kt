package com.black.kcalsearch.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 유저 프로필 테이블.
 * 단일 사용자 앱이므로 id = 1 고정.
 *
 * @param id        PK (항상 1)
 * @param nickname  닉네임
 * @param snsType   SNS 가입 타입 (NONE / GOOGLE / KAKAO / APPLE)
 * @param age       나이
 * @param gender    성별 (MALE / FEMALE)
 */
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
