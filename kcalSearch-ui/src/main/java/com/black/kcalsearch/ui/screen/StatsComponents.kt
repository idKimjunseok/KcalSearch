package com.black.kcalsearch.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.black.kcalsearch.ui.viewmodel.StatsFoodRow
import com.black.kcalsearch.ui.viewmodel.StatsPeriod
import kotlinx.collections.immutable.ImmutableList

// ─── Design tokens ────────────────────────────────────────────────────────────

private val StCardBg       = Color.White
private val StBorder       = Color(0xFFEBEBEB)
private val StBgPage       = Color(0xFFF7F7F5)
private val StAccentGreen  = Color(0xFF1D9E75)
private val StBlue         = Color(0xFF378ADD)
private val StTextPrimary  = Color(0xFF1A1A1A)
private val StTextSecondary = Color(0xFF6B6B6B)
private val StTextTertiary = Color(0xFFAAAAAA)
private val StTabSelected  = Color.White
private val StTabBg        = Color(0xFFEBEBEB)
private val StDivider      = Color(0xFFF0EEE8)
private val StBarBg        = Color(0xFFF0EEE8)

// ─── 기간 탭 ──────────────────────────────────────────────────────────────────

@Composable
fun StatsPeriodTabBar(
    selected: StatsPeriod,
    onSelect: (StatsPeriod) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(StTabBg)
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        StatsPeriod.entries.forEach { period ->
            val isSelected = period == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(7.dp))
                    .background(if (isSelected) StTabSelected else Color.Transparent)
                    .clickable { onSelect(period) }
                    .padding(vertical = 6.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = period.displayName,
                    fontSize = 11.sp,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                    color = if (isSelected) StAccentGreen else StTextTertiary,
                )
            }
        }
    }
}

// ─── 요약 카드 ────────────────────────────────────────────────────────────────

@Composable
fun StatsSummaryCard(
    avgKcal: String,
    totalKcal: String,
    recordDays: String,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = StCardBg),
        border = androidx.compose.foundation.BorderStroke(0.5.dp, StBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            StatsSummaryItem(
                value = avgKcal,
                label = "일평균 kcal",
                valueColor = StAccentGreen,
                modifier = Modifier.weight(1f),
            )
            StatsSummaryDivider()
            StatsSummaryItem(
                value = totalKcal,
                label = "총 섭취 kcal",
                valueColor = StAccentGreen,
                modifier = Modifier.weight(1f),
            )
            StatsSummaryDivider()
            StatsSummaryItem(
                value = recordDays,
                label = "기록일수",
                valueColor = StBlue,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun StatsSummaryItem(
    value: String,
    label: String,
    valueColor: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = value,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = valueColor,
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            fontSize = 9.sp,
            color = StTextTertiary,
        )
    }
}

@Composable
private fun StatsSummaryDivider(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .width(0.5.dp)
            .height(30.dp)
            .background(StBorder),
    )
}

// ─── 식단 리스트 카드 ─────────────────────────────────────────────────────────

@Composable
fun StatsFoodListCard(
    title: String,
    records: ImmutableList<StatsFoodRow>,
    modifier: Modifier = Modifier,
) {
    val maxKcal = records.filter { it.depth == 1 }.maxOfOrNull { it.kcal } ?: 1

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = StCardBg),
        border = androidx.compose.foundation.BorderStroke(0.5.dp, StBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
            Text(
                text = title,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = StTextSecondary,
            )
            Spacer(modifier = Modifier.height(8.dp))

            // 헤더 행
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp),
            ) {
                Text(
                    text = "구분",
                    fontSize = 9.sp,
                    color = StTextTertiary,
                    modifier = Modifier.width(48.dp),
                )
                Text("음식", fontSize = 9.sp, color = StTextTertiary, modifier = Modifier.weight(1f))
                Text(
                    text = "칼로리",
                    fontSize = 9.sp,
                    color = StTextTertiary,
                    modifier = Modifier.width(56.dp),
                )
            }
            HorizontalDivider(color = StDivider, thickness = 0.5.dp)

            if (records.isEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "기록이 없어요",
                    fontSize = 13.sp,
                    color = StTextTertiary,
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                )
                Spacer(modifier = Modifier.height(16.dp))
            } else {
                records.forEach { row ->
                    when (row.depth) {
                        0 -> StatsFoodGroupHeader(label = row.label)
                        else -> StatsFoodLeafRow(row = row, maxKcal = maxKcal)
                    }
                }
            }
        }
    }
}

@Composable
private fun StatsFoodGroupHeader(
    label: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = label,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        color = StTextPrimary,
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 10.dp, bottom = 4.dp),
    )
}

@Composable
private fun StatsFoodLeafRow(
    row: StatsFoodRow,
    maxKcal: Int,
    modifier: Modifier = Modifier,
) {
    val barProgress = if (maxKcal > 0) row.kcal.toFloat() / maxKcal else 0f

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 12.dp, top = 5.dp, bottom = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "- ${row.label}",
            fontSize = 10.sp,
            color = StTextSecondary,
            modifier = Modifier.width(48.dp),
        )
        Text(
            text = row.foods,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = StTextPrimary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Column(
            modifier = Modifier.width(56.dp),
            horizontalAlignment = Alignment.End,
        ) {
            Text(
                text = "%,d".format(row.kcal),
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = StAccentGreen,
            )
            Spacer(modifier = Modifier.height(3.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(StBarBg),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(barProgress)
                        .height(3.dp)
                        .background(StAccentGreen),
                )
            }
        }
    }
}
