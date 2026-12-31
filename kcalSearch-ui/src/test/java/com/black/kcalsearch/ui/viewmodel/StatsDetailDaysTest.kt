package com.black.kcalsearch.ui.viewmodel

import com.black.kcalsearch.domain.model.FoodRecord
import com.black.kcalsearch.domain.model.MealType
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class StatsDetailDaysTest {
    @Test
    fun `days and meals are ordered and repeated foods are kept`() {
        val days =
            listOf(
                record(day = 2, MealType.LUNCH, "rice", 300),
                record(day = 1, MealType.DINNER, "soup", 200),
                record(day = 1, MealType.BREAKFAST, "egg", 80),
                record(day = 1, MealType.BREAKFAST, "egg", 80),
            ).toDetailDays()

        assertThat(days.map { it.date.dayOfMonth }).containsExactly(1, 2).inOrder()
        assertThat(days.first().kcal).isEqualTo(360)
        assertThat(days.first().meals.map { it.mealType })
            .containsExactly(MealType.BREAKFAST, MealType.DINNER)
            .inOrder()
        assertThat(days.first().meals.first().foods).hasSize(2)
    }

    private fun record(
        day: Int,
        mealType: MealType,
        name: String,
        kcal: Int,
    ) = FoodRecord(
        id = 0,
        mealType = mealType,
        foodName = name,
        calories = kcal,
        fat = 0f,
        carbohydrate = 0f,
        protein = 0f,
        year = 2026,
        month = 1,
        day = day,
    )
}
