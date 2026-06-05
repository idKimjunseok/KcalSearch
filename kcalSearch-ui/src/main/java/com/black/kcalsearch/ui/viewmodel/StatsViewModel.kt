package com.black.kcalsearch.ui.viewmodel

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.black.kcalsearch.domain.model.FoodRecord
import com.black.kcalsearch.domain.repository.FoodRecordRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject

// ─── UI 모델 ──────────────────────────────────────────────────────────────────

enum class StatsPeriod(val displayName: String) {
    WEEK("주"),
    MONTH("월"),
    THREE_MONTH("3개월"),
    YEAR("년"),
}

@Immutable
data class StatsChartData(
    val title: String,
    val labels: ImmutableList<String>,
    val values: ImmutableList<Float>,
)

@Immutable
data class StatsFoodRecord(
    val date: String,
    val name: String,
    val kcal: Int,
)

@Immutable
data class StatsUiState(
    val period: StatsPeriod = StatsPeriod.WEEK,
    val avgKcal: String = "0",
    val totalKcal: String = "0",
    val recordDays: String = "0일",
    val chartData: StatsChartData = StatsChartData(
        title = "",
        labels = persistentListOf(),
        values = persistentListOf(),
    ),
    val foodRecords: ImmutableList<StatsFoodRecord> = persistentListOf(),
    val listTitle: String = "",
)

// ─── ViewModel ────────────────────────────────────────────────────────────────

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class StatsViewModel @Inject constructor(
    private val repository: FoodRecordRepository,
) : ViewModel() {

    private val _period = MutableStateFlow(StatsPeriod.WEEK)

    val uiState: StateFlow<StatsUiState> = _period
        .flatMapLatest { period ->
            val (start, end) = period.dateRange()
            repository.getByDateRange(start, end)
                .map { records -> buildUiState(records, period) }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = StatsUiState(),
        )

    fun selectPeriod(period: StatsPeriod) {
        _period.value = period
    }

    // ── 날짜 범위 ────────────────────────────────────────────────────────────

    private fun StatsPeriod.dateRange(): Pair<LocalDate, LocalDate> {
        val today = LocalDate.now()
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

    private fun buildUiState(records: List<FoodRecord>, period: StatsPeriod): StatsUiState {
        val totalKcal = records.sumOf { it.calories }
        val recordDayCount = records.map { Triple(it.year, it.month, it.day) }.distinct().size
        val avgKcal = if (recordDayCount > 0) totalKcal / recordDayCount else 0
        return StatsUiState(
            period = period,
            avgKcal = "%,d".format(avgKcal),
            totalKcal = "%,d".format(totalKcal),
            recordDays = "${recordDayCount}일",
            chartData = buildChartData(records, period),
            foodRecords = buildFoodRecords(records, period),
            listTitle = period.listTitle(),
        )
    }

    private fun buildChartData(records: List<FoodRecord>, period: StatsPeriod): StatsChartData {
        val today = LocalDate.now()
        return when (period) {
            StatsPeriod.WEEK -> {
                val monday = today.with(DayOfWeek.MONDAY)
                val days = (0..6).map { monday.plusDays(it.toLong()) }
                StatsChartData(
                    title = "이번 주 칼로리 섭취",
                    labels = days.map {
                        it.format(DateTimeFormatter.ofPattern("E", Locale.KOREAN)).take(1)
                    }.toImmutableList(),
                    values = days.map { day ->
                        records
                            .filter { it.year == day.year && it.month == day.monthValue && it.day == day.dayOfMonth }
                            .sumOf { it.calories }
                            .toFloat()
                    }.toImmutableList(),
                )
            }
            StatsPeriod.MONTH -> {
                val firstDay = today.withDayOfMonth(1)
                val lastDayOfMonth = today.lengthOfMonth()
                val weekRanges = listOf(1..7, 8..14, 15..21, 22..lastDayOfMonth)
                StatsChartData(
                    title = "이번 달 칼로리 섭취",
                    labels = listOf("1주", "2주", "3주", "4주").toImmutableList(),
                    values = weekRanges.map { range ->
                        records
                            .filter {
                                it.year == firstDay.year && it.month == firstDay.monthValue && it.day in range
                            }
                            .sumOf { it.calories }
                            .toFloat()
                    }.toImmutableList(),
                )
            }
            StatsPeriod.THREE_MONTH -> {
                val months = (2 downTo 0).map { today.minusMonths(it.toLong()) }
                StatsChartData(
                    title = "최근 3개월 칼로리 섭취",
                    labels = months.map {
                        it.format(DateTimeFormatter.ofPattern("M월"))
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
                    title = "올해 월별 칼로리 섭취",
                    labels = (1..12).map { "${it}월" }.toImmutableList(),
                    values = (1..12).map { m ->
                        records
                            .filter { it.year == year && it.month == m }
                            .sumOf { it.calories }
                            .toFloat()
                    }.toImmutableList(),
                )
            }
        }
    }

    private fun buildFoodRecords(
        records: List<FoodRecord>,
        period: StatsPeriod,
    ): ImmutableList<StatsFoodRecord> {
        val today = LocalDate.now()
        return when (period) {
            StatsPeriod.WEEK -> {
                val monday = today.with(DayOfWeek.MONDAY)
                (0..6).mapNotNull { offset ->
                    val day = monday.plusDays(offset.toLong())
                    val dayRecs = records.filter {
                        it.year == day.year && it.month == day.monthValue && it.day == day.dayOfMonth
                    }
                    if (dayRecs.isEmpty()) return@mapNotNull null
                    StatsFoodRecord(
                        date = day.format(DateTimeFormatter.ofPattern("E", Locale.KOREAN)).take(1),
                        name = dayRecs.joinToString(", ") { it.foodName },
                        kcal = dayRecs.sumOf { it.calories },
                    )
                }.toImmutableList()
            }
            StatsPeriod.MONTH -> {
                val firstDay = today.withDayOfMonth(1)
                val lastDayOfMonth = today.lengthOfMonth()
                listOf(1..7, 8..14, 15..21, 22..lastDayOfMonth).mapIndexedNotNull { idx, range ->
                    val weekRecs = records.filter {
                        it.year == firstDay.year && it.month == firstDay.monthValue && it.day in range
                    }
                    if (weekRecs.isEmpty()) return@mapIndexedNotNull null
                    StatsFoodRecord(
                        date = "${idx + 1}주",
                        name = weekRecs.map { it.foodName }.distinct().take(3).joinToString(", "),
                        kcal = weekRecs.sumOf { it.calories },
                    )
                }.toImmutableList()
            }
            StatsPeriod.THREE_MONTH -> {
                (2 downTo 0).mapNotNull { monthOffset ->
                    val m = today.minusMonths(monthOffset.toLong())
                    val monthRecs = records.filter { it.year == m.year && it.month == m.monthValue }
                    if (monthRecs.isEmpty()) return@mapNotNull null
                    StatsFoodRecord(
                        date = m.format(DateTimeFormatter.ofPattern("M월")),
                        name = monthRecs.map { it.foodName }.distinct().take(3).joinToString(", "),
                        kcal = monthRecs.sumOf { it.calories },
                    )
                }.toImmutableList()
            }
            StatsPeriod.YEAR -> {
                (1..12).mapNotNull { m ->
                    val monthRecs = records.filter { it.year == today.year && it.month == m }
                    if (monthRecs.isEmpty()) return@mapNotNull null
                    StatsFoodRecord(
                        date = "${m}월",
                        name = monthRecs.map { it.foodName }.distinct().take(3).joinToString(", "),
                        kcal = monthRecs.sumOf { it.calories },
                    )
                }.toImmutableList()
            }
        }
    }

    private fun StatsPeriod.listTitle(): String = when (this) {
        StatsPeriod.WEEK -> "이번 주 식단 기록"
        StatsPeriod.MONTH -> "이번 달 주별 기록"
        StatsPeriod.THREE_MONTH -> "3개월 월별 기록"
        StatsPeriod.YEAR -> "월별 식단 기록"
    }
}
