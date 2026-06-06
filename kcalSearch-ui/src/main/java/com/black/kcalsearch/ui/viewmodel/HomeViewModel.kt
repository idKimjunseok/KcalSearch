package com.black.kcalsearch.ui.viewmodel

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.black.kcalsearch.domain.model.FoodRecord
import com.black.kcalsearch.domain.model.MealType
import com.black.kcalsearch.domain.model.UserProfile
import com.black.kcalsearch.domain.repository.FoodRecordRepository
import com.black.kcalsearch.domain.repository.UserProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject

// ─── UI 모델 ──────────────────────────────────────────────────────────────────

data class MacroNutrient(
    val name: String,
    val current: Float,
    val goal: Float,
    val color: Color,
)

data class DietItem(
    val emoji: String,
    val mealTime: String,
    val name: String,
    val kcal: Int?,
    val isAddSlot: Boolean = false,
)

enum class DayStatus { DONE, TODAY, FUTURE }

data class WeekDay(
    val label: String,
    val status: DayStatus,
    val date: LocalDate,
)

data class HomeUiState(
    val dateLabel: String = "",
    val selectedDate: LocalDate = LocalDate.now(),
    val todayKcal: Int = 0,
    val goalKcal: Int = 2000,
    val macros: List<MacroNutrient> = emptyList(),
    val weekDays: List<WeekDay> = emptyList(),
    val dietItems: List<DietItem> = emptyList(),
)

private const val DEFAULT_GOAL_KCAL = 2000

// ─── ViewModel ────────────────────────────────────────────────────────────────

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class HomeViewModel
    @Inject
    constructor(
        private val repository: FoodRecordRepository,
        private val userProfileRepository: UserProfileRepository,
    ) : ViewModel() {
        private val _selectedDate = MutableStateFlow(LocalDate.now())

        val uiState: StateFlow<HomeUiState> =
            _selectedDate
                .flatMapLatest { date ->
                    val monday = date.with(DayOfWeek.MONDAY)
                    val sunday = monday.plusDays(6)
                    combine(
                        repository.getByDateRange(monday, sunday),
                        repository.getByDate(date.year, date.monthValue, date.dayOfMonth),
                        userProfileRepository.getProfile(),
                    ) { weekRecs, dayRecs, profile ->
                        buildUiState(weekRecs, dayRecs, profile, date)
                    }
                }.stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(5_000),
                    initialValue = HomeUiState(),
                )

        fun selectDate(date: LocalDate) {
            _selectedDate.value = date
        }

        // ── 상태 빌더 ──────────────────────────────────────────────────────────────

        private fun buildUiState(
            weekRecs: List<FoodRecord>,
            dayRecs: List<FoodRecord>,
            profile: UserProfile?,
            selected: LocalDate,
        ): HomeUiState {
            val today = LocalDate.now()
            val monday = selected.with(DayOfWeek.MONDAY)

            // 주간 요일 칩
            val weekDays =
                (0..6).map { offset ->
                    val day = monday.plusDays(offset.toLong())
                    val label =
                        day
                            .format(DateTimeFormatter.ofPattern("E", Locale.KOREAN))
                            .replace(".", "")
                            .take(1)
                    val hasRecs =
                        weekRecs.any {
                            it.year == day.year && it.month == day.monthValue &&
                                it.day == day.dayOfMonth
                        }
                    val status =
                        when {
                            day.isEqual(today) -> DayStatus.TODAY
                            hasRecs && day.isBefore(today) -> DayStatus.DONE
                            else -> DayStatus.FUTURE
                        }
                    WeekDay(label = label, status = status, date = day)
                }

            // 선택된 날짜의 식단 목록 (식사 타입별 1행)
            val dietItems =
                MealType.entries.map { mealType ->
                    val records = dayRecs.filter { it.mealType == mealType }
                    if (records.isEmpty()) {
                        DietItem(
                            emoji = mealType.icon,
                            mealTime = mealType.displayName,
                            name = "아직 기록 없음",
                            kcal = null,
                            isAddSlot = true,
                        )
                    } else {
                        val combined = records.joinToString(", ") { it.foodName }
                        DietItem(
                            emoji = mealType.icon,
                            mealTime = mealType.displayName,
                            name = combined,
                            kcal = records.sumOf { it.calories },
                        )
                    }
                }

            // 총 칼로리 & 영양소
            val totalCal = dayRecs.sumOf { it.calories }
            val totalProtein = dayRecs.sumOf { it.protein.toDouble() }.toFloat()
            val totalCarbs = dayRecs.sumOf { it.carbohydrate.toDouble() }.toFloat()
            val totalFat = dayRecs.sumOf { it.fat.toDouble() }.toFloat()

            val macros =
                listOf(
                    MacroNutrient("단백질", totalProtein, 117f, Color(0xFF378ADD)),
                    MacroNutrient("탄수화물", totalCarbs, 368f, Color(0xFFEF9F27)),
                    MacroNutrient("지방", totalFat, 91f, Color(0xFFD85A30)),
                )

            val dateLabel =
                selected.format(
                    DateTimeFormatter.ofPattern("M월 d일 E요일", Locale.KOREAN),
                )

            return HomeUiState(
                dateLabel = dateLabel,
                selectedDate = selected,
                todayKcal = totalCal,
                goalKcal = profile?.dailyCaloriesKcal ?: DEFAULT_GOAL_KCAL,
                macros = macros,
                weekDays = weekDays,
                dietItems = dietItems,
            )
        }

        // ── MealType 확장 ─────────────────────────────────────────────────────────

        private val MealType.icon get() =
            when (this) {
                MealType.BREAKFAST -> "🌅"
                MealType.LUNCH -> "☀️"
                MealType.DINNER -> "🌙"
                MealType.SNACK -> "🍌"
            }
    }
