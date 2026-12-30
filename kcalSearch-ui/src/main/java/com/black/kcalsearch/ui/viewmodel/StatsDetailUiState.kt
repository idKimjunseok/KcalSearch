package com.black.kcalsearch.ui.viewmodel

import androidx.compose.runtime.Immutable
import com.black.kcalsearch.domain.model.FoodRecord
import com.black.kcalsearch.domain.model.MealType
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import java.time.LocalDate

@Immutable
data class StatsDetailUiState(
    val title: String,
    val totalKcal: Int,
    val days: ImmutableList<StatsDetailDay>,
)

@Immutable
data class StatsDetailDay(
    val date: LocalDate,
    val kcal: Int,
    val meals: ImmutableList<StatsDetailMeal>,
)

@Immutable
data class StatsDetailMeal(
    val mealType: MealType,
    val foods: ImmutableList<StatsDetailFood>,
)

@Immutable
data class StatsDetailFood(
    val name: String,
    val kcal: Int,
)

/** Groups records by day, then by meal, keeping every food including repeats. */
internal fun List<FoodRecord>.toDetailDays(): ImmutableList<StatsDetailDay> =
    groupBy { LocalDate.of(it.year, it.month, it.day) }
        .toSortedMap()
        .map { (date, dayRecords) ->
            StatsDetailDay(
                date = date,
                kcal = dayRecords.sumOf { it.calories },
                meals =
                    dayRecords
                        .groupBy { it.mealType }
                        .toSortedMap()
                        .map { (mealType, records) ->
                            StatsDetailMeal(
                                mealType = mealType,
                                foods =
                                    records
                                        .map { StatsDetailFood(it.foodName, it.calories) }
                                        .toImmutableList(),
                            )
                        }.toImmutableList(),
            )
        }.toImmutableList()
