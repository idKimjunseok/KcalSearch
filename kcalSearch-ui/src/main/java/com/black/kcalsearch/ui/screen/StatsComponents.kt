package com.black.kcalsearch.ui.screen

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.black.kcalsearch.resources.R
import com.black.kcalsearch.ui.theme.KcalColors
import com.black.kcalsearch.ui.theme.KcalSearchTheme
import com.black.kcalsearch.ui.viewmodel.StatsFoodRow
import com.black.kcalsearch.ui.viewmodel.StatsPeriod
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

// ─── 기간 탭 ──────────────────────────────────────────────────────────────────

private val PillSpring = springOf(stiffness = 380f, damping = 30f)

@Composable
fun StatsPeriodTabBar(
    selected: StatsPeriod,
    onSelect: (StatsPeriod) -> Unit,
    modifier: Modifier = Modifier,
) {
    val pillPosition =
        animateFloatAsState(
            targetValue = selected.ordinal.toFloat(),
            animationSpec = PillSpring,
            label = "period_pill",
        )

    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(KcalColors.Border)
                .padding(3.dp)
                .drawBehind {
                    val tabWidth = size.width / StatsPeriod.entries.size
                    drawRoundRect(
                        color = KcalColors.Surface,
                        topLeft = Offset(pillPosition.value * tabWidth, 0f),
                        size = Size(tabWidth, size.height),
                        cornerRadius = CornerRadius(7.dp.toPx()),
                    )
                }.selectableGroup(),
    ) {
        StatsPeriod.entries.forEach { period ->
            val isSelected = period == selected
            val textColor by animateColorAsState(
                targetValue = if (isSelected) KcalColors.AccentGreen else KcalColors.TextSecondary,
                animationSpec = tween(durationMillis = 200),
                label = "period_text",
            )
            Box(
                modifier =
                    Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(7.dp))
                        .selectable(
                            selected = isSelected,
                            role = Role.Tab,
                            onClick = { onSelect(period) },
                        ).padding(vertical = 7.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(period.tabLabelRes()),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = textColor,
                )
            }
        }
    }
}

// ─── 요약 카드 ────────────────────────────────────────────────────────────────

@Composable
fun StatsSummaryCard(
    totalKcal: String,
    recordDays: String,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = KcalColors.Surface),
        border = androidx.compose.foundation.BorderStroke(0.5.dp, KcalColors.Border),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            StatsSummaryItem(
                value = totalKcal,
                label = stringResource(R.string.stats_total_kcal),
                valueColor = KcalColors.AccentGreen,
                modifier = Modifier.weight(1f),
            )
            StatsSummaryDivider()
            StatsSummaryItem(
                value = recordDays,
                label = stringResource(R.string.stats_record_days),
                valueColor = KcalColors.MacroProtein,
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
            color = KcalColors.TextHint,
        )
    }
}

@Composable
private fun StatsSummaryDivider(modifier: Modifier = Modifier) {
    Box(
        modifier =
            modifier
                .width(0.5.dp)
                .height(30.dp)
                .background(KcalColors.Border),
    )
}

// ─── 식단 리스트 카드 ─────────────────────────────────────────────────────────

@Composable
fun StatsFoodListCard(
    title: String,
    records: ImmutableList<StatsFoodRow>,
    modifier: Modifier = Modifier,
) {
    val maxKcal =
        remember(records) {
            records.filter { it.depth == 1 }.maxOfOrNull { it.kcal } ?: 1
        }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = KcalColors.Surface),
        border = androidx.compose.foundation.BorderStroke(0.5.dp, KcalColors.Border),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
            Text(
                text = title,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = KcalColors.TextSecondary,
            )
            Spacer(modifier = Modifier.height(8.dp))

            // 헤더 행
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp),
            ) {
                Text(
                    text = stringResource(R.string.stats_list_header_category),
                    fontSize = 9.sp,
                    color = KcalColors.TextHint,
                    modifier = Modifier.width(48.dp),
                )
                Text(
                    text = stringResource(R.string.stats_list_header_food),
                    fontSize = 9.sp,
                    color = KcalColors.TextHint,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = stringResource(R.string.stats_list_header_calories),
                    fontSize = 9.sp,
                    color = KcalColors.TextHint,
                    modifier = Modifier.width(56.dp),
                )
            }
            HorizontalDivider(color = KcalColors.Divider, thickness = 0.5.dp)

            if (records.isEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = stringResource(R.string.stats_no_records),
                    fontSize = 13.sp,
                    color = KcalColors.TextHint,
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
        color = KcalColors.TextPrimary,
        modifier =
            modifier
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
        modifier =
            modifier
                .fillMaxWidth()
                .padding(start = 12.dp, top = 5.dp, bottom = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "- ${row.label}",
            fontSize = 10.sp,
            color = KcalColors.TextSecondary,
            modifier = Modifier.width(48.dp),
        )
        Text(
            text = row.foods,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = KcalColors.TextPrimary,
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
                color = KcalColors.AccentGreen,
            )
            Spacer(modifier = Modifier.height(3.dp))
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(KcalColors.Divider),
            ) {
                Box(
                    modifier =
                        Modifier
                            .fillMaxWidth(barProgress)
                            .height(3.dp)
                            .background(KcalColors.AccentGreen),
                )
            }
        }
    }
}

// ─── Preview ──────────────────────────────────────────────────────────────────

@Preview(showBackground = true, locale = "ko")
@Composable
private fun StatsPeriodTabBarPreview() {
    KcalSearchTheme {
        StatsPeriodTabBar(selected = StatsPeriod.MONTH, onSelect = {})
    }
}

@Preview(showBackground = true, locale = "ko")
@Composable
private fun StatsSummaryCardPreview() {
    KcalSearchTheme {
        StatsSummaryCard(
            totalKcal = "12,950",
            recordDays = stringResource(R.string.stats_record_days_format, 7),
        )
    }
}

@Preview(showBackground = true, locale = "ko")
@Composable
private fun StatsFoodListCardPreview() {
    KcalSearchTheme {
        StatsFoodListCard(
            title = stringResource(R.string.stats_list_title_week),
            records =
                persistentListOf(
                    StatsFoodRow(depth = 0, label = "월", foods = "", kcal = 0),
                    StatsFoodRow(depth = 1, label = "아침", foods = "토스트, 우유", kcal = 420),
                    StatsFoodRow(depth = 1, label = "점심", foods = "비빔밥", kcal = 820),
                ),
        )
    }
}
