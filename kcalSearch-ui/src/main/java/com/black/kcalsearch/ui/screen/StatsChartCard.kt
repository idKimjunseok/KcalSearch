package com.black.kcalsearch.ui.screen

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.black.kcalsearch.resources.R
import com.black.kcalsearch.ui.theme.KcalColors
import com.black.kcalsearch.ui.theme.KcalSearchTheme
import com.black.kcalsearch.ui.viewmodel.StatsChartData
import com.black.kcalsearch.ui.viewmodel.StatsPeriod
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import kotlin.math.sqrt

// ─── Motion ───────────────────────────────────────────────────────────────────

/** Converts a physical damping coefficient (mass = 1) to the ratio Compose expects. */
internal fun springOf(
    stiffness: Float,
    damping: Float,
): SpringSpec<Float> =
    spring(dampingRatio = damping / (2f * sqrt(stiffness)), stiffness = stiffness)

private val PointSpring = springOf(stiffness = 200f, damping = 17f)
private val NumberSpring = springOf(stiffness = 160f, damping = 22f)
private const val POINT_STAGGER_MS = 30L

// ─── 차트 카드 ────────────────────────────────────────────────────────────────

@Composable
fun StatsChartCard(
    chartData: StatsChartData,
    title: String,
    avgKcal: Int,
    goalKcal: Int?,
    period: StatsPeriod,
    onSelectPeriod: (StatsPeriod) -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = KcalColors.Surface),
        border = BorderStroke(0.5.dp, KcalColors.Border),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        color = KcalColors.TextSecondary,
                    )
                    RollingAverage(avgKcal = avgKcal)
                }
                if (goalKcal != null && goalKcal > 0) {
                    GoalRatioChip(ratioPercent = avgKcal * 100f / goalKcal)
                }
            }
            StatsLineChart(
                labels = chartData.labels,
                values = chartData.values,
                recommendedKcal = chartData.recommendedKcal,
                modifier =
                    Modifier
                        .padding(vertical = 14.dp)
                        .fillMaxWidth()
                        .height(114.dp),
            )
            StatsPeriodTabBar(selected = period, onSelect = onSelectPeriod)
        }
    }
}

@Composable
private fun RollingAverage(
    avgKcal: Int,
    modifier: Modifier = Modifier,
) {
    val value by animateFloatAsState(avgKcal.toFloat(), NumberSpring, label = "avg_kcal")
    Row(modifier = modifier) {
        Text(
            text = "%,d".format(value.roundToInt().coerceAtLeast(0)),
            style =
                TextStyle(
                    fontSize = 34.sp,
                    lineHeight = 40.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-0.02).em,
                    fontFeatureSettings = "tnum",
                    color = KcalColors.TextPrimary,
                ),
            modifier = Modifier.alignByBaseline(),
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = stringResource(R.string.stats_kcal_per_day),
            fontSize = 13.sp,
            color = KcalColors.TextSecondary,
            modifier = Modifier.alignByBaseline(),
        )
    }
}

@Composable
private fun GoalRatioChip(
    ratioPercent: Float,
    modifier: Modifier = Modifier,
) {
    val value by animateFloatAsState(ratioPercent, NumberSpring, label = "goal_ratio")
    val isOverGoal = ratioPercent > 100f
    Text(
        text =
            stringResource(
                R.string.stats_goal_ratio_format,
                value.roundToInt().coerceAtLeast(0),
            ),
        style =
            TextStyle(
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                fontFeatureSettings = "tnum",
                color = if (isOverGoal) KcalColors.Warning else KcalColors.AccentGreen,
            ),
        modifier =
            modifier
                .background(
                    color = if (isOverGoal) KcalColors.WarningBg else KcalColors.AccentGreenLight,
                    shape = CircleShape,
                ).padding(horizontal = 9.dp, vertical = 4.dp),
    )
}

// ─── Canvas 라인 차트 ─────────────────────────────────────────────────────────

private typealias PointSprings = ImmutableList<Animatable<Float, AnimationVector1D>>

/** Reads the smooth curve through [knots] at [fraction] (0..1) of its width. */
internal fun sampleCurve(
    knots: List<Float>,
    fraction: Float,
): Float {
    if (knots.size < 2) return knots.firstOrNull() ?: 0f
    val position = fraction.coerceIn(0f, 1f) * (knots.size - 1)
    val i = position.toInt().coerceAtMost(knots.size - 2)
    val t = position - i
    val p1 = knots[i]
    val p2 = knots[i + 1]
    val c1 = p1 + (p2 - (knots.getOrNull(i - 1) ?: p1)) / 6f
    val c2 = p2 - ((knots.getOrNull(i + 2) ?: p2) - p1) / 6f
    val u = 1f - t
    return u * u * u * p1 + 3f * u * u * t * c1 + 3f * u * t * t * c2 + t * t * t * p2
}

/**
 * One spring per point. Periods have different point counts, so new springs pick up
 * the height and velocity of the curve currently on screen and continue from there.
 */
@Composable
private fun rememberPointSprings(targets: ImmutableList<Float>): PointSprings {
    val isPreview = LocalInspectionMode.current
    var springs: PointSprings by remember {
        mutableStateOf(
            targets.map { Animatable(if (isPreview) it else 0f) }.toImmutableList(),
        )
    }
    LaunchedEffect(targets) {
        val heights = springs.map { it.value }
        val velocities = springs.map { it.velocity }
        val lastIndex = (targets.size - 1).coerceAtLeast(1)
        val next =
            List(targets.size) { Animatable(sampleCurve(heights, it.toFloat() / lastIndex)) }
        springs = next.toImmutableList()
        next.forEachIndexed { i, point ->
            val velocity = sampleCurve(velocities, i.toFloat() / lastIndex)
            launch {
                delay(i * POINT_STAGGER_MS)
                point.animateTo(targets[i], PointSpring, initialVelocity = velocity)
            }
        }
    }
    return springs
}

@Composable
private fun StatsLineChart(
    labels: ImmutableList<String>,
    values: ImmutableList<Float>,
    recommendedKcal: Int?,
    modifier: Modifier = Modifier,
) {
    val maxValue =
        maxOf(values.maxOrNull() ?: 0f, recommendedKcal?.toFloat() ?: 0f, 100f) * 1.06f
    val targets = remember(values, maxValue) { values.map { it / maxValue }.toImmutableList() }
    val springs = rememberPointSprings(targets)
    // How far across the axis the curve reaches: 1 when every label has a value.
    val extent =
        animateFloatAsState(
            targetValue = (values.size - 1f).coerceAtLeast(0f) / (labels.size - 1).coerceAtLeast(1),
            animationSpec = PointSpring,
            label = "curve_extent",
        )
    val goalHeight =
        animateFloatAsState(
            targetValue = (recommendedKcal ?: 0) / maxValue,
            animationSpec = PointSpring,
            label = "goal_line",
        )

    val textMeasurer = rememberTextMeasurer()
    val labelStyle = TextStyle(fontSize = 10.sp, color = KcalColors.TextSecondary)
    val goalStyle =
        TextStyle(fontSize = 10.sp, color = KcalColors.Warning, fontWeight = FontWeight.SemiBold)
    val goalText = stringResource(R.string.stats_chart_recommended)

    Canvas(modifier = modifier) {
        if (springs.isEmpty()) return@Canvas

        val chartH = size.height - 18.dp.toPx()
        val padX = 5.dp.toPx()
        val padY = 8.dp.toPx()
        val chartW = size.width - padX * 2

        fun xPos(
            index: Int,
            count: Int,
        ) = padX + index.toFloat() / (count - 1).coerceAtLeast(1) * chartW

        val curveScale = extent.value.coerceIn(0f, 1f)

        fun yPos(height: Float) =
            padY + (1f - height.coerceIn(-0.05f, 1.05f)) * (chartH - padY * 2)

        // ── 권장 칼로리 점선 ─────────────────────────────────────────────────
        if (recommendedKcal != null) {
            val y = yPos(goalHeight.value)
            drawLine(
                color = KcalColors.Warning,
                start = Offset(padX, y),
                end = Offset(padX + chartW, y),
                strokeWidth = 1.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 5.dp.toPx())),
            )
            val label = textMeasurer.measure(goalText, goalStyle)
            drawText(label, topLeft = Offset(padX, y - label.size.height - 1.dp.toPx()))
        }

        // ── 곡선 + 채우기 ────────────────────────────────────────────────────
        val points =
            springs.mapIndexed { i, spring ->
                val x = padX + (xPos(i, springs.size) - padX) * curveScale
                Offset(x, yPos(spring.value))
            }
        val line =
            Path().apply {
                moveTo(points.first().x, points.first().y)
                for (i in 0 until points.lastIndex) {
                    val p1 = points[i]
                    val p2 = points[i + 1]
                    val c1 = p1 + (p2 - (points.getOrNull(i - 1) ?: p1)) / 6f
                    val c2 = p2 - ((points.getOrNull(i + 2) ?: p2) - p1) / 6f
                    cubicTo(c1.x, c1.y, c2.x, c2.y, p2.x, p2.y)
                }
            }
        val area =
            Path().apply {
                addPath(line)
                lineTo(points.last().x, chartH)
                lineTo(points.first().x, chartH)
                close()
            }
        drawPath(
            path = area,
            brush =
                Brush.verticalGradient(
                    colors = listOf(KcalColors.AccentGreen.copy(alpha = 0.32f), Color.Transparent),
                    endY = chartH,
                ),
        )
        drawPath(
            path = line,
            color = KcalColors.AccentGreen,
            style =
                Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
        drawCircle(KcalColors.AccentGreen, radius = 4.5.dp.toPx(), center = points.last())

        // ── X축 레이블 ───────────────────────────────────────────────────────
        val labelStep = if (labels.size > 8) 2 else 1
        for (i in labels.indices step labelStep) {
            val label = textMeasurer.measure(labels[i], labelStyle)
            val maxX = (size.width - label.size.width).coerceAtLeast(0f)
            val x = (xPos(i, labels.size) - label.size.width / 2f).coerceIn(0f, maxX)
            drawText(label, topLeft = Offset(x, size.height - label.size.height))
        }
    }
}

// ─── Preview ──────────────────────────────────────────────────────────────────

@Preview(showBackground = true, locale = "ko")
@Composable
private fun StatsChartCardPreview() {
    KcalSearchTheme {
        StatsChartCard(
            chartData =
                StatsChartData(
                    labels = persistentListOf("월", "화", "수", "목", "금", "토", "일"),
                    values = persistentListOf(1700f, 2100f, 1750f, 1900f, 2300f, 1500f, 1800f),
                    recommendedKcal = 2000,
                ),
            title = stringResource(R.string.stats_chart_title_week),
            avgKcal = 1864,
            goalKcal = 2000,
            period = StatsPeriod.WEEK,
            onSelectPeriod = {},
        )
    }
}
