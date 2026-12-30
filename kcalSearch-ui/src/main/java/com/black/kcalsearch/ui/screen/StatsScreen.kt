package com.black.kcalsearch.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.black.kcalsearch.resources.R
import com.black.kcalsearch.ui.theme.KcalColors
import com.black.kcalsearch.ui.theme.KcalSearchTheme
import com.black.kcalsearch.ui.util.OnResume
import com.black.kcalsearch.ui.viewmodel.StatsChartData
import com.black.kcalsearch.ui.viewmodel.StatsFoodRow
import com.black.kcalsearch.ui.viewmodel.StatsPeriod
import com.black.kcalsearch.ui.viewmodel.StatsUiState
import com.black.kcalsearch.ui.viewmodel.StatsViewModel
import kotlinx.collections.immutable.persistentListOf

// ─── Screen ───────────────────────────────────────────────────────────────────

@Composable
fun StatsScreen(
    modifier: Modifier = Modifier,
    viewModel: StatsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    OnResume { viewModel.refreshToday() }

    StatsContent(
        uiState = uiState,
        onSelectPeriod = viewModel::selectPeriod,
        modifier = modifier,
    )
}

@Composable
private fun StatsContent(
    uiState: StatsUiState,
    onSelectPeriod: (StatsPeriod) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(KcalColors.BgPageWarm)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 18.dp),
    ) {
        Text(
            text = stringResource(R.string.tab_stats),
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = KcalColors.TextPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(14.dp))

        StatsPeriodTabBar(
            selected = uiState.period,
            onSelect = onSelectPeriod,
        )

        Spacer(modifier = Modifier.height(12.dp))

        StatsSummaryCard(
            avgKcal = uiState.avgKcal,
            totalKcal = uiState.totalKcal,
            recordDays = stringResource(R.string.stats_record_days_format, uiState.recordDayCount),
        )

        Spacer(modifier = Modifier.height(10.dp))

        StatsChartCard(
            chartData = uiState.chartData,
            title = stringResource(uiState.period.chartTitleRes()),
        )

        Spacer(modifier = Modifier.height(10.dp))

        StatsFoodListCard(
            title = stringResource(uiState.period.listTitleRes()),
            records = uiState.foodRecords,
        )

        Spacer(modifier = Modifier.height(24.dp))
    }
}

// ─── period → string resource 매핑 ────────────────────────────────────────────

internal fun StatsPeriod.chartTitleRes(): Int = when (this) {
    StatsPeriod.WEEK -> R.string.stats_chart_title_week
    StatsPeriod.MONTH -> R.string.stats_chart_title_month
    StatsPeriod.THREE_MONTH -> R.string.stats_chart_title_3month
    StatsPeriod.YEAR -> R.string.stats_chart_title_year
}

internal fun StatsPeriod.listTitleRes(): Int = when (this) {
    StatsPeriod.WEEK -> R.string.stats_list_title_week
    StatsPeriod.MONTH -> R.string.stats_list_title_month
    StatsPeriod.THREE_MONTH -> R.string.stats_list_title_3month
    StatsPeriod.YEAR -> R.string.stats_list_title_year
}

internal fun StatsPeriod.tabLabelRes(): Int = when (this) {
    StatsPeriod.WEEK -> R.string.stats_period_week
    StatsPeriod.MONTH -> R.string.stats_period_month
    StatsPeriod.THREE_MONTH -> R.string.stats_period_3month
    StatsPeriod.YEAR -> R.string.stats_period_year
}

// ─── Preview ──────────────────────────────────────────────────────────────────

@Preview(showBackground = true, locale = "ko")
@Composable
private fun StatsContentPreview() {
    KcalSearchTheme {
        StatsContent(
            uiState =
                StatsUiState(
                    period = StatsPeriod.WEEK,
                    avgKcal = "1,850",
                    totalKcal = "5,550",
                    recordDayCount = 3,
                    chartData =
                        StatsChartData(
                            labels = persistentListOf("월", "화", "수", "목", "금", "토", "일"),
                            values = persistentListOf(1700f, 2100f, 1750f, 0f, 0f, 0f, 0f),
                            recommendedKcal = 2000,
                        ),
                    foodRecords =
                        persistentListOf(
                            StatsFoodRow(depth = 0, label = "월", foods = "", kcal = 0),
                            StatsFoodRow(depth = 1, label = "아침", foods = "토스트, 우유", kcal = 700),
                            StatsFoodRow(depth = 1, label = "점심", foods = "비빔밥", kcal = 1000),
                            StatsFoodRow(depth = 0, label = "화", foods = "", kcal = 0),
                            StatsFoodRow(depth = 1, label = "저녁", foods = "삼겹살, 밥", kcal = 2100),
                            StatsFoodRow(depth = 0, label = "수", foods = "", kcal = 0),
                            StatsFoodRow(depth = 1, label = "점심", foods = "돈가스, 우동", kcal = 1750),
                        ),
                ),
            onSelectPeriod = {},
        )
    }
}

@Preview(showBackground = true, locale = "ko")
@Composable
private fun StatsContentEmptyPreview() {
    KcalSearchTheme {
        StatsContent(
            uiState = StatsUiState(),
            onSelectPeriod = {},
        )
    }
}
