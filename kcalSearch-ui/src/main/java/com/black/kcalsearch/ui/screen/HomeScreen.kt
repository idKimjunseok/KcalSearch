package com.black.kcalsearch.ui.screen

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.black.kcalsearch.resources.R
import com.black.kcalsearch.ui.theme.KcalColors
import com.black.kcalsearch.ui.theme.KcalSearchTheme
import com.black.kcalsearch.ui.util.OnResume
import com.black.kcalsearch.ui.viewmodel.DayStatus
import com.black.kcalsearch.ui.viewmodel.DietItem
import com.black.kcalsearch.ui.viewmodel.HomeUiState
import com.black.kcalsearch.ui.viewmodel.HomeViewModel
import com.black.kcalsearch.ui.viewmodel.MacroKind
import com.black.kcalsearch.ui.viewmodel.MacroNutrient
import com.black.kcalsearch.ui.viewmodel.WeekDay
import java.time.LocalDate

// ─── Home Screen ──────────────────────────────────────────────────────────────

@Composable
fun HomeScreen(
    viewModel: HomeViewModel = hiltViewModel(),
    onNavigateToMeasure: () -> Unit = {},
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    OnResume { viewModel.refreshToday() }

    HomeContent(
        uiState = uiState,
        onDaySelected = viewModel::selectDate,
        onNavigateToMeasure = onNavigateToMeasure,
    )
}

@Composable
internal fun HomeContent(
    uiState: HomeUiState,
    onDaySelected: (LocalDate) -> Unit,
    onNavigateToMeasure: () -> Unit,
) {
    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .background(KcalColors.BgPage)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
    ) {
        Spacer(Modifier.height(20.dp))

        Text(
            text = uiState.dateLabel,
            color = KcalColors.TextTertiary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(16.dp))
        CalorieSummaryCard(uiState = uiState)

        Spacer(Modifier.height(16.dp))
        MacroNutrientsCard(macros = uiState.macros)

        Spacer(Modifier.height(16.dp))
        WeeklyDietCard(
            uiState = uiState,
            onDaySelected = onDaySelected,
            onAddClick = onNavigateToMeasure,
        )

        Spacer(Modifier.height(28.dp))
    }
}

// ─── Home: CalorieSummaryCard ─────────────────────────────────────────────────

@Composable
fun CalorieSummaryCard(uiState: HomeUiState) {
    val progress = (uiState.todayKcal.toFloat() / uiState.goalKcal.toFloat()).coerceIn(0f, 1f)
    val remaining = uiState.goalKcal - uiState.todayKcal

    HomeCard {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            DonutChart(
                progress = progress,
                trackColor = KcalColors.Track,
                progressColor = KcalColors.PrimaryBlue,
                size = 104.dp,
                strokeWidth = 12.dp,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "%,d".format(uiState.todayKcal),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = KcalColors.TextPrimary,
                    )
                    Text(
                        stringResource(R.string.kcal_unit),
                        fontSize = 11.sp,
                        color = KcalColors.TextTertiary,
                    )
                }
            }

            Spacer(Modifier.width(20.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    stringResource(R.string.home_today_intake),
                    color = KcalColors.TextTertiary,
                    fontSize = 13.sp,
                )
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = "%,d".format(uiState.todayKcal),
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = KcalColors.TextPrimary,
                    )
                    Text(
                        text = stringResource(R.string.kcal_goal_format, uiState.goalKcal),
                        fontSize = 14.sp,
                        color = KcalColors.TextTertiary,
                        modifier = Modifier.padding(bottom = 5.dp),
                    )
                }
                Spacer(Modifier.height(10.dp))
                NutrientProgressBar(
                    progress = progress,
                    color = KcalColors.PrimaryBlue,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text =
                        if (remaining >= 0) {
                            stringResource(R.string.home_kcal_remaining, remaining)
                        } else {
                            stringResource(R.string.home_kcal_over, -remaining)
                        },
                    color = KcalColors.TextTertiary,
                    fontSize = 13.sp,
                )
            }
        }
    }
}

// ─── Home: MacroNutrientsCard ─────────────────────────────────────────────────

@Composable
fun MacroNutrientsCard(macros: List<MacroNutrient>) {
    HomeCard {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                stringResource(R.string.home_nutrients),
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = KcalColors.TextPrimary,
            )
            Spacer(Modifier.height(16.dp))
            macros.forEachIndexed { index, macro ->
                MacroRow(macro = macro)
                if (index < macros.lastIndex) Spacer(Modifier.height(14.dp))
            }
        }
    }
}

@Composable
private fun MacroRow(macro: MacroNutrient) {
    val progress = (macro.current / macro.goal).coerceIn(0f, 1f)
    val color =
        when (macro.kind) {
            MacroKind.PROTEIN -> KcalColors.MacroProtein
            MacroKind.CARBS -> KcalColors.MacroCarbs
            MacroKind.FAT -> KcalColors.MacroFat
        }
    val name =
        stringResource(
            when (macro.kind) {
                MacroKind.PROTEIN -> R.string.nutrition_protein
                MacroKind.CARBS -> R.string.nutrition_carbs
                MacroKind.FAT -> R.string.nutrition_fat
            },
        )
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier =
                Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(color),
        )
        Spacer(Modifier.width(8.dp))
        Text(
            name,
            fontSize = 14.sp,
            color = KcalColors.TextPrimary,
            modifier = Modifier.width(52.dp),
        )
        Spacer(Modifier.width(8.dp))
        NutrientProgressBar(
            progress = progress,
            color = color,
            modifier = Modifier.weight(1f),
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text =
                buildString {
                    append("${macro.current.toInt()} /\n${macro.goal.toInt()}g")
                },
            fontSize = 12.sp,
            color = KcalColors.TextTertiary,
            textAlign = TextAlign.End,
            lineHeight = 16.sp,
            modifier = Modifier.width(52.dp),
        )
    }
}

// ─── Home: WeeklyDietCard ─────────────────────────────────────────────────────

@Composable
fun WeeklyDietCard(
    uiState: HomeUiState,
    onDaySelected: (LocalDate) -> Unit,
    onAddClick: () -> Unit,
) {
    HomeCard {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                stringResource(R.string.home_diet_this_week),
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = KcalColors.TextPrimary,
            )
            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                uiState.weekDays.forEach { day ->
                    WeekDayChip(
                        weekDay = day,
                        isSelected = day.date.isEqual(uiState.selectedDate),
                        onClick = { onDaySelected(day.date) },
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(KcalColors.Track),
            )

            uiState.dietItems.forEach { item ->
                DietListItem(item = item, onAddClick = onAddClick)
            }
        }
    }
}

@Composable
private fun WeekDayChip(
    weekDay: WeekDay,
    isSelected: Boolean = false,
    onClick: () -> Unit = {},
) {
    val iconRes =
        when (weekDay.status) {
            DayStatus.TODAY -> R.drawable.ic_check_today
            DayStatus.TODAY_NO_RECORD -> R.drawable.ic_check_today_empty
            DayStatus.DONE -> R.drawable.ic_check_done
            DayStatus.FUTURE -> R.drawable.ic_check_empty
        }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(onClick = onClick),
    ) {
        Text(
            weekDay.label,
            fontSize = 12.sp,
            color = if (isSelected) KcalColors.AccentGreen else KcalColors.TextTertiary,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            modifier = Modifier.padding(bottom = 6.dp),
        )
        Image(
            painter = painterResource(iconRes),
            contentDescription = weekDay.label,
            modifier = Modifier.size(36.dp),
        )
    }
}

// ─── Home: DietListItem ───────────────────────────────────────────────────────

@Composable
fun DietListItem(
    item: DietItem,
    onAddClick: () -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier =
                Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(KcalColors.BgPage),
            contentAlignment = Alignment.Center,
        ) {
            Text(item.emoji, fontSize = 24.sp)
        }

        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(item.mealTime, fontSize = 11.sp, color = KcalColors.TextTertiary)
            Spacer(Modifier.height(2.dp))
            Text(
                text = item.name ?: stringResource(R.string.home_diet_no_record),
                fontSize = 14.sp,
                fontWeight = if (item.isAddSlot) FontWeight.Normal else FontWeight.Medium,
                color = if (item.isAddSlot) KcalColors.TextTertiary else KcalColors.TextPrimary,
            )
        }

        if (item.isAddSlot) {
            Text(
                text = stringResource(R.string.record_add),
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = KcalColors.AccentGreen,
                modifier = Modifier.clickable { onAddClick() },
            )
        } else {
            item.kcal?.let {
                Text(
                    text = stringResource(R.string.kcal_format, it),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = KcalColors.TextPrimary,
                )
            }
        }
    }
}

// ─── Common UI: DonutChart ────────────────────────────────────────────────────

@Composable
fun DonutChart(
    progress: Float,
    trackColor: Color,
    progressColor: Color,
    size: Dp,
    strokeWidth: Dp,
    centerContent: @Composable BoxScope.() -> Unit = {},
) {
    // 정적 프리뷰는 애니메이션 첫 프레임만 그리므로 최종 값에서 시작한다.
    val initialProgress = if (LocalInspectionMode.current) progress else 0f
    var target by remember { mutableFloatStateOf(initialProgress) }
    val animated by animateFloatAsState(
        targetValue = target,
        animationSpec = tween(durationMillis = 1200),
        label = "donut",
    )
    LaunchedEffect(progress) { target = progress }

    Box(
        modifier = Modifier.size(size),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = strokeWidth.toPx()
            val inset = stroke / 2f
            val arcSize = Size(this.size.width - stroke, this.size.height - stroke)
            val topLeft = Offset(inset, inset)

            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
            drawArc(
                color = progressColor,
                startAngle = -90f,
                sweepAngle = 360f * animated,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
        }
        centerContent()
    }
}

// ─── Common UI: NutrientProgressBar ──────────────────────────────────────────

@Composable
fun NutrientProgressBar(
    progress: Float,
    color: Color,
    modifier: Modifier = Modifier,
    trackColor: Color = KcalColors.Track,
    barHeight: Dp = 7.dp,
) {
    // 정적 프리뷰는 애니메이션 첫 프레임만 그리므로 최종 값에서 시작한다.
    val initialProgress = if (LocalInspectionMode.current) progress else 0f
    var target by remember { mutableFloatStateOf(initialProgress) }
    val animated by animateFloatAsState(
        targetValue = target,
        animationSpec = tween(durationMillis = 900),
        label = "bar",
    )
    LaunchedEffect(progress) { target = progress }

    Canvas(modifier = modifier.height(barHeight)) {
        val radius = CornerRadius(this.size.height / 2)
        drawRoundRect(color = trackColor, cornerRadius = radius)
        if (animated > 0f) {
            drawRoundRect(
                color = color,
                size = Size(this.size.width * animated, this.size.height),
                cornerRadius = radius,
            )
        }
    }
}

// ─── Common UI: HomeCard ──────────────────────────────────────────────────────

@Composable
private fun HomeCard(content: @Composable () -> Unit) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = KcalColors.Surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        content()
    }
}

// ─── Preview ──────────────────────────────────────────────────────────────────

internal val previewHomeUiState: HomeUiState
    get() {
        val monday = LocalDate.of(2026, 1, 5)
        return HomeUiState(
            dateLabel = "1월 7일 수요일",
            selectedDate = monday.plusDays(2),
            todayKcal = 1240,
            goalKcal = 2000,
            macros =
                listOf(
                    MacroNutrient(MacroKind.PROTEIN, current = 62f, goal = 117f),
                    MacroNutrient(MacroKind.CARBS, current = 180f, goal = 368f),
                    MacroNutrient(MacroKind.FAT, current = 35f, goal = 91f),
                ),
            weekDays =
                listOf("월", "화", "수", "목", "금", "토", "일").mapIndexed { index, label ->
                    WeekDay(
                        label = label,
                        status =
                            when {
                                index < 2 -> DayStatus.DONE
                                index == 2 -> DayStatus.TODAY
                                else -> DayStatus.FUTURE
                            },
                        date = monday.plusDays(index.toLong()),
                    )
                },
            dietItems =
                listOf(
                    DietItem(emoji = "🌅", mealTime = "아침", name = "토스트, 우유", kcal = 420),
                    DietItem(emoji = "☀️", mealTime = "점심", name = "비빔밥", kcal = 820),
                    DietItem("🌙", mealTime = "저녁", name = null, kcal = null, isAddSlot = true),
                    DietItem("🍌", mealTime = "간식", name = null, kcal = null, isAddSlot = true),
                ),
        )
    }

@Preview(showBackground = true, heightDp = 960, locale = "ko")
@Composable
private fun HomeContentPreview() {
    KcalSearchTheme {
        HomeContent(
            uiState = previewHomeUiState,
            onDaySelected = {},
            onNavigateToMeasure = {},
        )
    }
}
