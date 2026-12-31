package com.black.kcalsearch.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * AI 분석 결과를 기반으로 저장되는 식단 기록 테이블.
 *
 * @param id           자동 증가 PK
 * @param mealType     식사 타입 (BREAKFAST / LUNCH / DINNER / SNACK)
 * @param foodName     음식 이름 (AI 분석 결과)
 * @param calories     칼로리 (kcal)
 * @param fat          지방 (g)
 * @param carbohydrate 탄수화물 (g)
 * @param protein      단백질 (g)
 * @param year         년
 * @param month        월 (1–12)
 * @param day          일 (1–31)
 * @param dayOfWeek    요일 (MON / TUE / WED / THU / FRI / SAT / SUN)
 */
@Entity(tableName = "food_record")
data class FoodRecordEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Long = 0L,

    @ColumnInfo(name = "meal_type")
    val mealType: MealType,

    @ColumnInfo(name = "food_name")
    val foodName: String,

    @ColumnInfo(name = "calories")
    val calories: Int,

    @ColumnInfo(name = "fat")
    val fat: Float,

    @ColumnInfo(name = "carbohydrate")
    val carbohydrate: Float,

    @ColumnInfo(name = "protein")
    val protein: Float,

    @ColumnInfo(name = "year")
    val year: Int,

    @ColumnInfo(name = "month")
    val month: Int,

    @ColumnInfo(name = "day")
    val day: Int,

    @ColumnInfo(name = "day_of_week")
    val dayOfWeek: DayOfWeek,

    /** 분석에 사용된 음식 이미지 파일의 절대 경로. 텍스트 검색으로 저장된 경우 null. */
    @ColumnInfo(name = "image_path")
    val imagePath: String? = null,
)

enum class MealType(val displayName: String) {
    BREAKFAST("아침"),
    LUNCH("점심"),
    DINNER("저녁"),
    SNACK("간식"),
}

enum class DayOfWeek(val displayName: String) {
    MON("월"),
    TUE("화"),
    WED("수"),
    THU("목"),
    FRI("금"),
    SAT("토"),
    SUN("일"),
}
