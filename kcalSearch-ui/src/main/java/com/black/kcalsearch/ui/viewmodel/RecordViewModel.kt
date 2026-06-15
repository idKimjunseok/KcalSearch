package com.black.kcalsearch.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.black.kcalsearch.domain.model.FoodRecord
import com.black.kcalsearch.domain.model.MealType
import com.black.kcalsearch.domain.repository.FoodRecordRepository
import com.black.kcalsearch.resources.R
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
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

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class RecordViewModel
    @Inject
    constructor(
        private val repository: FoodRecordRepository,
        @ApplicationContext private val context: Context,
    ) : ViewModel() {
        private val _today = MutableStateFlow(LocalDate.now())

        val uiState: StateFlow<RecordUiState> =
            _today
                .flatMapLatest { today ->
                    repository
                        .getByDate(today.year, today.monthValue, today.dayOfMonth)
                        .map { records -> records.toUiState(today) }
                }
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(5_000),
                    initialValue = RecordUiState(),
                )

        /** 화면이 다시 포그라운드로 돌아왔을 때 호출한다. 자정을 넘겼다면 오늘 날짜로 갱신한다. */
        fun refreshToday() {
            val now = LocalDate.now()
            if (now != _today.value) {
                _today.value = now
            }
        }

        private fun List<FoodRecord>.toUiState(today: LocalDate): RecordUiState {
            val label =
                today.format(
                    DateTimeFormatter.ofPattern(
                        context.getString(R.string.date_pattern_month_day_weekday_short),
                        Locale.getDefault(),
                    ),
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
