package com.black.kcalsearch.ui.screen

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.black.kcalsearch.resources.R
import com.black.kcalsearch.ui.theme.KcalColors
import com.black.kcalsearch.ui.theme.KcalSearchTheme
import com.black.kcalsearch.ui.viewmodel.StatsDateRange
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

/** Emits the card as separate lazy items so a year of records only composes visible rows. */
fun LazyListScope.statsFoodListCard(
    title: String,
    records: ImmutableList<StatsFoodRow>,
    maxKcal: Int,
    onRowClick: (StatsDateRange) -> Unit,
) {
    item(key = "food_header", contentType = "food_header") {
        StatsFoodListHeader(
            title = title,
            modifier =
                Modifier
                    .cardSegment(isFirst = true, isLast = false)
                    .padding(start = 14.dp, end = 14.dp, top = 12.dp),
        )
    }
    if (records.isEmpty()) {
        item(key = "food_empty", contentType = "food_empty") {
            Text(
                text = stringResource(R.string.stats_no_records),
                fontSize = 13.sp,
                color = KcalColors.TextHint,
                textAlign = TextAlign.Center,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .cardSegment(isFirst = false, isLast = true)
                        .padding(top = 16.dp, bottom = 28.dp),
            )
        }
    }
    itemsIndexed(records, contentType = { _, row -> row.depth }) { index, row ->
        val isLast = index == records.lastIndex
        val rowModifier =
            Modifier
                .cardSegment(isFirst = false, isLast = isLast)
                .then(row.range?.let { Modifier.clickable { onRowClick(it) } } ?: Modifier)
                .padding(horizontal = 14.dp)
                .padding(bottom = if (isLast) 12.dp else 0.dp)
        when (row.depth) {
            0 -> StatsFoodGroupHeader(label = row.label, modifier = rowModifier)
            else -> StatsFoodLeafRow(row = row, maxKcal = maxKcal, modifier = rowModifier)
        }
    }
}

/** Draws one vertical slice of a rounded, bordered card. */
private fun Modifier.cardSegment(
    isFirst: Boolean,
    isLast: Boolean,
): Modifier =
    drawBehind {
        val radius = 18.dp.toPx()
        val stroke = 0.5.dp.toPx()
        val top = if (isFirst) stroke / 2 else -radius * 2
        val bottom = if (isLast) size.height - stroke / 2 else size.height + radius * 2
        val topLeft = Offset(stroke / 2, top)
        val cardSize = Size(size.width - stroke, bottom - top)
        clipRect {
            drawRoundRect(KcalColors.Surface, topLeft, cardSize, CornerRadius(radius))
            drawRoundRect(
                color = KcalColors.Border,
                topLeft = topLeft,
                size = cardSize,
                cornerRadius = CornerRadius(radius),
                style = Stroke(stroke),
            )
        }
    }

@Composable
private fun StatsFoodListHeader(
    title: String,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = title,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = KcalColors.TextSecondary,
        )
        Spacer(modifier = Modifier.height(8.dp))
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
                .heightIn(min = if (row.range != null) 48.dp else 0.dp)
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
        if (row.range != null) {
            Text(
                text = "›",
                fontSize = 18.sp,
                color = KcalColors.TextTertiary,
                modifier = Modifier.padding(start = 8.dp),
            )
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
        val title = stringResource(R.string.stats_list_title_week)
        LazyColumn {
            statsFoodListCard(
                title = title,
                maxKcal = 820,
                onRowClick = {},
                records =
                    persistentListOf(
                        StatsFoodRow(depth = 0, label = "월", foods = "", kcal = 0),
                        StatsFoodRow(depth = 1, label = "아침", foods = "토스트, 우유", kcal = 420),
                        StatsFoodRow(depth = 1, label = "점심", foods = "비빔밥", kcal = 820),
                    ),
            )
        }
    }
}
