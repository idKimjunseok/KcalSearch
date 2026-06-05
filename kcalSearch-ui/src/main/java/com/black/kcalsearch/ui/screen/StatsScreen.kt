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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.black.kcalsearch.ui.viewmodel.StatsViewModel

// ─── Screen ───────────────────────────────────────────────────────────────────

@Composable
fun StatsScreen(
    viewModel: StatsViewModel = hiltViewModel(),
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF7F7F5))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 18.dp),
    ) {
        Text(
            text = "통계",
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF1A1A1A),
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(14.dp))

        StatsPeriodTabBar(
            selected = uiState.period,
            onSelect = viewModel::selectPeriod,
        )

        Spacer(modifier = Modifier.height(12.dp))

        StatsSummaryCard(
            avgKcal = uiState.avgKcal,
            totalKcal = uiState.totalKcal,
            recordDays = uiState.recordDays,
        )

        Spacer(modifier = Modifier.height(10.dp))

        StatsChartCard(chartData = uiState.chartData)

        Spacer(modifier = Modifier.height(10.dp))

        StatsFoodListCard(
            title = uiState.listTitle,
            records = uiState.foodRecords,
        )

        Spacer(modifier = Modifier.height(24.dp))
    }
}
