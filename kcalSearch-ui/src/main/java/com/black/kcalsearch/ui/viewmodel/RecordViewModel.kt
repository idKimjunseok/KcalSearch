package com.black.kcalsearch.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.black.kcalsearch.domain.model.FoodRecord
import com.black.kcalsearch.domain.model.MealType
import com.black.kcalsearch.domain.usecase.GetTodayFoodRecordsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class MealSection(
    val mealType: MealType,
    val items: List<FoodRecord>,
    val totalCalories: Int,
    val totalCarbs: Float,
    val totalFat: Float,
    val totalProtein: Float,
)

data class RecordUiState(
    val todayLabel: String = "",
    val meals: List<MealSection> = emptyList(),
    val grandTotalCalories: Int = 0,
    val grandTotalCarbs: Float = 0f,
    val grandTotalFat: Float = 0f,
    val grandTotalProtein: Float = 0f,
)

@HiltViewModel
class RecordViewModel
    @Inject
    constructor(
        getTodayFoodRecordsUseCase: GetTodayFoodRecordsUseCase,
    ) : ViewModel() {
        val uiState: StateFlow<RecordUiState> =
            getTodayFoodRecordsUseCase()
                .map { records -> records.toUiState() }
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(5_000),
                    initialValue = RecordUiState(),
                )

        private fun List<FoodRecord>.toUiState(): RecordUiState {
            val today = java.time.LocalDate.now()
            val label =
                today.format(
                    java.time.format.DateTimeFormatter
                        .ofPattern("M월 d일 (E)", java.util.Locale.KOREAN),
                )

            val meals =
                MealType.entries.map { mealType ->
                    val items = filter { it.mealType == mealType }
                    MealSection(
                        mealType = mealType,
                        items = items,
                        totalCalories = items.sumOf { it.calories },
                        totalCarbs = items.sumOf { it.carbohydrate.toDouble() }.toFloat(),
                        totalFat = items.sumOf { it.fat.toDouble() }.toFloat(),
                        totalProtein = items.sumOf { it.protein.toDouble() }.toFloat(),
                    )
                }

            return RecordUiState(
                todayLabel = label,
                meals = meals,
                grandTotalCalories = sumOf { it.calories },
                grandTotalCarbs = sumOf { it.carbohydrate.toDouble() }.toFloat(),
                grandTotalFat = sumOf { it.fat.toDouble() }.toFloat(),
                grandTotalProtein = sumOf { it.protein.toDouble() }.toFloat(),
            )
        }
    }
