package com.black.kcalsearch.ui.viewmodel

import android.content.Context
import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.black.kcalsearch.domain.model.FoodRecord
import com.black.kcalsearch.domain.model.MealType
import com.black.kcalsearch.domain.repository.FoodRecordRepository
import com.black.kcalsearch.domain.repository.UserProfileRepository
import com.black.kcalsearch.resources.R
import com.black.kcalsearch.ui.model.labelRes
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject

// ─── UI 모델 ──────────────────────────────────────────────────────────────────

enum class StatsPeriod {
    WEEK,
    MONTH,
    THREE_MONTH,
    YEAR,
}

/** values는 오늘까지만 담기므로 labels보다 짧을 수 있다. */
@Immutable
data class StatsChartData(
    val labels: ImmutableList<String>,
    val values: ImmutableList<Float>,
    val recommendedKcal: Int? = null,
)

@Immutable
data class StatsFoodRow(
    val depth: Int,          // 0: 그룹 헤더 / 1: leaf (음식 행)
    val label: String,       // 그룹: "목"/"1주"/"4월" · leaf: "아침"/"월"/"1주차"
    val foods: String,       // leaf에만 채워짐 (음식명 콤마 연결)
    val kcal: Int,           // leaf에만 채워짐 (그룹은 0)
    val range: StatsDateRange? = null, // 상세 시트를 열 수 있는 행에만 채워짐
)

/** weekOfMonth가 null이면 하루, 아니면 해당 월의 n주차를 뜻한다. */
@Immutable
data class StatsDateRange(
    val start: LocalDate,
    val end: LocalDate,
    val weekOfMonth: Int? = null,
)

@Immutable
data class StatsUiState(
    val period: StatsPeriod = StatsPeriod.WEEK,
    val avgKcal: Int = 0,
    val goalKcal: Int? = null,
    val totalKcal: String = "0",
    val recordDayCount: Int = 0,
    val chartData: StatsChartData = StatsChartData(
        labels = persistentListOf(),
        values = persistentListOf(),
    ),
    val foodRecords: ImmutableList<StatsFoodRow> = persistentListOf(),
)

/** 아직 오지 않은 구간은 제외하되, 미래 날짜로 저장된 기록이 있으면 그 구간까지 유지한다. */
internal fun List<Float>.untilToday(elapsedCount: Int): List<Float> =
    take(maxOf(elapsedCount, indexOfLast { it > 0f } + 1))

// ─── ViewModel ────────────────────────────────────────────────────────────────

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class StatsViewModel @Inject constructor(
    private val repository: FoodRecordRepository,
    private val userProfileRepository: UserProfileRepository,
    @ApplicationContext private val context: Context,
) : ViewModel() {

    private val _period = MutableStateFlow(StatsPeriod.WEEK)
    private val _detailRange = MutableStateFlow<StatsDateRange?>(null)
    private val _today = MutableStateFlow(LocalDate.now())

    val uiState: StateFlow<StatsUiState> = combine(_period, _today) { period, today ->
        period to today
    }
        .flatMapLatest { (period, today) ->
            val (start, end) = period.dateRange(today)
            combine(
                repository.getByDateRange(start, end),
                userProfileRepository.getProfile(),
            ) { records, profile ->
                buildUiState(records, period, profile?.dailyCaloriesKcal, today)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = StatsUiState(),
        )

    /** 상세 시트에 표시할 기록. null이면 시트를 닫는다. */
    val detail: StateFlow<StatsDetailUiState?> = _detailRange
        .flatMapLatest { range ->
            if (range == null) {
                flowOf(null)
            } else {
                repository.getByDateRange(range.start, range.end).map { records ->
                    StatsDetailUiState(
                        title = range.title(),
                        totalKcal = records.sumOf { it.calories },
                        days = records.toDetailDays(),
                    )
                }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = null,
        )

    fun selectPeriod(period: StatsPeriod) {
        _period.value = period
    }

    fun openDetail(range: StatsDateRange) {
        _detailRange.value = range
    }

    fun closeDetail() {
        _detailRange.value = null
    }

    private fun StatsDateRange.title(): String =
        if (weekOfMonth == null) {
            start.format(
                DateTimeFormatter.ofPattern(
                    context.getString(R.string.date_pattern_month_day_weekday_short),
                    Locale.getDefault(),
                ),
            )
        } else {
            val week = context.getString(R.string.stats_label_week_ordinal, weekOfMonth)
            "${start.format(monthFormatter)} $week"
        }

    /** 화면이 다시 포그라운드로 돌아왔을 때 호출한다. 자정을 넘겼다면 오늘 날짜로 갱신한다. */
    fun refreshToday() {
        val now = LocalDate.now()
        if (now != _today.value) {
            _today.value = now
        }
    }

    private val monthFormatter: DateTimeFormatter
        get() = DateTimeFormatter.ofPattern(
            context.getString(R.string.date_pattern_month_short),
            Locale.getDefault(),
        )

    // ── 날짜 범위 ────────────────────────────────────────────────────────────

    private fun StatsPeriod.dateRange(today: LocalDate): Pair<LocalDate, LocalDate> {
        return when (this) {
            StatsPeriod.WEEK -> {
                val monday = today.with(DayOfWeek.MONDAY)
                monday to monday.plusDays(6)
            }
            StatsPeriod.MONTH -> {
                today.withDayOfMonth(1) to today.withDayOfMonth(today.lengthOfMonth())
            }
            StatsPeriod.THREE_MONTH -> {
                today.minusMonths(2).withDayOfMonth(1) to today
            }
            StatsPeriod.YEAR -> {
                today.withDayOfYear(1) to today
            }
        }
    }

    // ── UiState 빌더 ─────────────────────────────────────────────────────────

    private fun buildUiState(
        records: List<FoodRecord>,
        period: StatsPeriod,
        dailyCaloriesKcal: Int?,
        today: LocalDate,
    ): StatsUiState {
        val totalKcal = records.sumOf { it.calories }
        val recordDayCount = records.map { Triple(it.year, it.month, it.day) }.distinct().size
        val avgKcal = if (recordDayCount > 0) totalKcal / recordDayCount else 0
        return StatsUiState(
            period = period,
            avgKcal = avgKcal,
            goalKcal = dailyCaloriesKcal,
            totalKcal = "%,d".format(totalKcal),
            recordDayCount = recordDayCount,
            chartData = buildChartData(records, period, dailyCaloriesKcal, today),
            foodRecords = buildFoodRecords(records, period, today),
        )
    }

    private fun buildChartData(
        records: List<FoodRecord>,
        period: StatsPeriod,
        dailyCaloriesKcal: Int?,
        today: LocalDate,
    ): StatsChartData {
        return when (period) {
            StatsPeriod.WEEK -> {
                val monday = today.with(DayOfWeek.MONDAY)
                val days = (0..6).map { monday.plusDays(it.toLong()) }
                StatsChartData(
                    labels = days.map {
                        it.format(DateTimeFormatter.ofPattern("E", Locale.getDefault())).take(1)
                    }.toImmutableList(),
                    values = days.map { day ->
                        records
                            .filter { it.year == day.year && it.month == day.monthValue && it.day == day.dayOfMonth }
                            .sumOf { it.calories }
                            .toFloat()
                    }.untilToday(today.dayOfWeek.value).toImmutableList(),
                    recommendedKcal = dailyCaloriesKcal,
                )
            }
            StatsPeriod.MONTH -> {
                val firstDay = today.withDayOfMonth(1)
                val lastDayOfMonth = today.lengthOfMonth()
                val weekRanges = listOf(1..7, 8..14, 15..21, 22..lastDayOfMonth)
                StatsChartData(
                    labels = (1..4).map {
                        context.getString(R.string.stats_label_week_short, it)
                    }.toImmutableList(),
                    values = weekRanges.map { range ->
                        records
                            .filter {
                                it.year == firstDay.year && it.month == firstDay.monthValue && it.day in range
                            }
                            .sumOf { it.calories }
                            .toFloat()
                    }.untilToday(weekRanges.count { it.first <= today.dayOfMonth })
                        .toImmutableList(),
                )
            }
            StatsPeriod.THREE_MONTH -> {
                val months = (2 downTo 0).map { today.minusMonths(it.toLong()) }
                StatsChartData(
                    labels = months.map {
                        it.format(monthFormatter)
                    }.toImmutableList(),
                    values = months.map { m ->
                        records
                            .filter { it.year == m.year && it.month == m.monthValue }
                            .sumOf { it.calories }
                            .toFloat()
                    }.toImmutableList(),
                )
            }
            StatsPeriod.YEAR -> {
                val year = today.year
                StatsChartData(
                    labels = (1..12).map { m ->
                        LocalDate.of(year, m, 1).format(monthFormatter)
                    }.toImmutableList(),
                    values = (1..12).map { m ->
                        records
                            .filter { it.year == year && it.month == m }
                            .sumOf { it.calories }
                            .toFloat()
                    }.untilToday(today.monthValue).toImmutableList(),
                )
            }
        }
    }

    private fun buildFoodRecords(
        records: List<FoodRecord>,
        period: StatsPeriod,
        today: LocalDate,
    ): ImmutableList<StatsFoodRow> {
        val rows = mutableListOf<StatsFoodRow>()

        when (period) {
            StatsPeriod.WEEK -> {
                val monday = today.with(DayOfWeek.MONDAY)
                (0..6).forEach { offset ->
                    val day = monday.plusDays(offset.toLong())
                    val dayRecs = records.filter {
                        it.year == day.year && it.month == day.monthValue && it.day == day.dayOfMonth
                    }
                    if (dayRecs.isEmpty()) return@forEach

                    val dayLabel = day.format(DateTimeFormatter.ofPattern("E", Locale.getDefault())).take(1)
                    rows += StatsFoodRow(depth = 0, label = dayLabel, foods = "", kcal = 0)

                    MealType.entries.forEach { meal ->
                        val mealRecs = dayRecs.filter { it.mealType == meal }
                        if (mealRecs.isEmpty()) return@forEach
                        rows += StatsFoodRow(
                            depth = 1,
                            label = context.getString(meal.labelRes()),
                            foods = mealRecs.joinToString(", ") { it.foodName },
                            kcal = mealRecs.sumOf { it.calories },
                        )
                    }
                }
            }

            StatsPeriod.MONTH -> {
                val firstDay = today.withDayOfMonth(1)
                val lastDayOfMonth = today.lengthOfMonth()
                val weekRanges = listOf(1..7, 8..14, 15..21, 22..lastDayOfMonth)

                weekRanges.forEachIndexed { weekIdx, range ->
                    val weekRecs = records.filter {
                        it.year == firstDay.year &&
                            it.month == firstDay.monthValue &&
                            it.day in range
                    }
                    if (weekRecs.isEmpty()) return@forEachIndexed

                    rows += StatsFoodRow(
                        depth = 0,
                        label = context.getString(R.string.stats_label_week_short, weekIdx + 1),
                        foods = "",
                        kcal = 0,
                    )

                    range.forEach { dayNum ->
                        val dayRecs = weekRecs.filter { it.day == dayNum }
                        if (dayRecs.isEmpty()) return@forEach
                        val date = firstDay.withDayOfMonth(dayNum)
                        val dayLabel = date
                            .format(DateTimeFormatter.ofPattern("E", Locale.getDefault()))
                            .take(1)
                        rows += StatsFoodRow(
                            depth = 1,
                            label = dayLabel,
                            foods = dayRecs.map { it.foodName }.distinct().joinToString(", "),
                            kcal = dayRecs.sumOf { it.calories },
                            range = StatsDateRange(start = date, end = date),
                        )
                    }
                }
            }

            StatsPeriod.THREE_MONTH -> {
                (2 downTo 0).forEach { monthOffset ->
                    val m = today.minusMonths(monthOffset.toLong())
                    val monthRecs = records.filter {
                        it.year == m.year && it.month == m.monthValue
                    }
                    if (monthRecs.isEmpty()) return@forEach

                    rows += StatsFoodRow(depth = 0, label = m.format(monthFormatter), foods = "", kcal = 0)
                    rows += weeklyLeavesWithinMonth(monthRecs, m)
                }
            }

            StatsPeriod.YEAR -> {
                (1..12).forEach { m ->
                    val monthRecs = records.filter { it.year == today.year && it.month == m }
                    if (monthRecs.isEmpty()) return@forEach

                    val monthDate = LocalDate.of(today.year, m, 1)
                    rows += StatsFoodRow(depth = 0, label = monthDate.format(monthFormatter), foods = "", kcal = 0)
                    rows += weeklyLeavesWithinMonth(monthRecs, monthDate)
                }
            }
        }

        return rows.toImmutableList()
    }

    private fun weeklyLeavesWithinMonth(
        monthRecs: List<FoodRecord>,
        month: LocalDate,
    ): List<StatsFoodRow> {
        val weekRanges = listOf(1..7, 8..14, 15..21, 22..month.lengthOfMonth())
        return weekRanges.mapIndexedNotNull { weekIdx, range ->
            val weekRecs = monthRecs.filter { it.day in range }
            if (weekRecs.isEmpty()) return@mapIndexedNotNull null
            StatsFoodRow(
                depth = 1,
                label = context.getString(R.string.stats_label_week_ordinal, weekIdx + 1),
                foods = weekRecs.map { it.foodName }.distinct().joinToString(", "),
                kcal = weekRecs.sumOf { it.calories },
                range = StatsDateRange(
                    start = month.withDayOfMonth(range.first),
                    end = month.withDayOfMonth(range.last),
                    weekOfMonth = weekIdx + 1,
                ),
            )
        }
    }

}
