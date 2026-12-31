package com.black.kcalsearch.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.black.kcalsearch.domain.model.FoodRecord
import com.black.kcalsearch.domain.model.MealType
import com.black.kcalsearch.domain.model.UserProfile
import com.black.kcalsearch.domain.repository.FoodRecordRepository
import com.black.kcalsearch.domain.repository.UserProfileRepository
import com.black.kcalsearch.resources.R
import com.black.kcalsearch.ui.model.labelRes
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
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

enum class MacroKind { PROTEIN, CARBS, FAT }

data class MacroNutrient(
    val kind: MacroKind,
    val current: Float,
    val goal: Float,
)

/**
 * UI 표시 모델. name이 null이면 placeholder("아직 기록 없음")로 표시한다.
 * (ViewModel은 Context를 받지 않으므로 placeholder 문구는 UI에서 stringResource로 해석)
 */
data class DietItem(
    val emoji: String,
    val mealTime: String,
    val name: String?,
    val kcal: Int?,
    val isAddSlot: Boolean = false,
)

enum class DayStatus { DONE, TODAY, TODAY_NO_RECORD, FUTURE }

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
        @ApplicationContext private val context: Context,
    ) : ViewModel() {
        private val _selectedDate = MutableStateFlow(LocalDate.now())
        private val _today = MutableStateFlow(LocalDate.now())

        val uiState: StateFlow<HomeUiState> =
            combine(_selectedDate, _today) { date, today -> date to today }
                .flatMapLatest { (date, today) ->
                    val monday = date.with(DayOfWeek.MONDAY)
                    val sunday = monday.plusDays(6)
                    combine(
                        repository.getByDateRange(monday, sunday),
                        repository.getByDate(date.year, date.monthValue, date.dayOfMonth),
                        userProfileRepository.getProfile(),
                    ) { weekRecs, dayRecs, profile ->
                        buildUiState(weekRecs, dayRecs, profile, date, today)
                    }
                }.stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(5_000),
                    initialValue = HomeUiState(),
                )

        fun selectDate(date: LocalDate) {
            _selectedDate.value = date
        }

        /**
         * 화면이 다시 포그라운드로 돌아왔을 때 호출한다.
         * 자정을 넘겨 날짜가 바뀐 경우, "오늘"을 보고 있던 상태였다면 새 오늘 날짜로 갱신한다.
         * 사용자가 과거 날짜를 직접 선택해 둔 상태라면 그 선택을 유지한다.
         */
        fun refreshToday() {
            val now = LocalDate.now()
            if (now == _today.value) return

            if (_selectedDate.value == _today.value) {
                _selectedDate.value = now
            }
            _today.value = now
        }

        // ── 상태 빌더 ──────────────────────────────────────────────────────────────

        private fun buildUiState(
            weekRecs: List<FoodRecord>,
            dayRecs: List<FoodRecord>,
            profile: UserProfile?,
            selected: LocalDate,
            today: LocalDate,
        ): HomeUiState {
            val monday = selected.with(DayOfWeek.MONDAY)

            // 주간 요일 칩
            val weekDays =
                (0..6).map { offset ->
                    val day = monday.plusDays(offset.toLong())
                    val label =
                        day
                            .format(DateTimeFormatter.ofPattern("E", Locale.getDefault()))
                            .replace(".", "")
                            .take(1)
                    val hasRecs =
                        weekRecs.any {
                            it.year == day.year && it.month == day.monthValue &&
                                it.day == day.dayOfMonth
                        }
                    val status =
                        when {
                            day.isEqual(today) -> if (hasRecs) DayStatus.TODAY else DayStatus.TODAY_NO_RECORD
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
                            mealTime = context.getString(mealType.labelRes()),
                            name = null,
                            kcal = null,
                            isAddSlot = true,
                        )
                    } else {
                        val combined = records.joinToString(", ") { it.foodName }
                        DietItem(
                            emoji = mealType.icon,
                            mealTime = context.getString(mealType.labelRes()),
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
                    MacroNutrient(MacroKind.PROTEIN, totalProtein, 117f),
                    MacroNutrient(MacroKind.CARBS, totalCarbs, 368f),
                    MacroNutrient(MacroKind.FAT, totalFat, 91f),
                )

            val dateLabel =
                selected.format(
                    DateTimeFormatter.ofPattern(
                        context.getString(R.string.date_pattern_month_day_weekday),
                        Locale.getDefault(),
                    ),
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
