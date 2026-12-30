package com.black.kcalsearch.ui.screen

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.black.kcalsearch.resources.R
import com.black.kcalsearch.ui.theme.KcalColors
import com.black.kcalsearch.ui.theme.KcalSearchTheme
import com.black.kcalsearch.ui.viewmodel.StatsChartData
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

// ─── 차트 카드 ────────────────────────────────────────────────────────────────

@Composable
fun StatsChartCard(
    chartData: StatsChartData,
    title: String,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = KcalColors.Surface),
        border = androidx.compose.foundation.BorderStroke(0.5.dp, KcalColors.Border),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(
            modifier = Modifier.padding(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 10.dp),
        ) {
            Text(
                text = title,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = KcalColors.TextSecondary,
            )
            Spacer(modifier = Modifier.height(10.dp))
            StatsLineChart(
                labels = chartData.labels,
                values = chartData.values,
                recommendedKcal = chartData.recommendedKcal,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(130.dp),
            )
        }
    }
}

// ─── Canvas 라인 차트 ─────────────────────────────────────────────────────────

@Composable
private fun StatsLineChart(
    labels: ImmutableList<String>,
    values: ImmutableList<Float>,
    recommendedKcal: Int?,
    modifier: Modifier = Modifier,
) {
    val textMeasurer = rememberTextMeasurer()
    val yLabelStyle = TextStyle(fontSize = 7.sp, color = KcalColors.Chevron)
    val xLabelStyle = TextStyle(fontSize = 8.sp, color = KcalColors.TextHint)
    val recommendedLabelStyle =
        TextStyle(
            fontSize = 8.sp,
            color = KcalColors.Warning,
            fontWeight = FontWeight.SemiBold,
        )
    val recommendedLabelText = stringResource(R.string.stats_chart_recommended)

    Canvas(modifier = modifier) {
        if (values.isEmpty()) return@Canvas

        val padL = 32.dp.toPx()
        val padR = 8.dp.toPx()
        val padT = 12.dp.toPx()
        val padB = 28.dp.toPx()
        val chartW = size.width - padL - padR
        val chartH = size.height - padT - padB

        val rawMax = listOfNotNull(values.maxOrNull(), recommendedKcal?.toFloat()).max()
        val maxVal = rawMax.coerceAtLeast(100f) * 1.12f
        val minVal = (values.minOrNull() ?: 0f).let { if (it > 0f) it * 0.88f else 0f }
        val range = (maxVal - minVal).coerceAtLeast(1f)

        val lastIndex = (values.size - 1).coerceAtLeast(1)

        fun xPos(i: Int) = padL + (i.toFloat() / lastIndex) * chartW

        fun yPos(v: Float) = padT + chartH - ((v - minVal) / range) * chartH

        // ── 그리드 라인 ───────────────────────────────────────────────────────
        listOf(0.25f, 0.5f, 0.75f, 1f).forEach { t ->
            drawLine(
                color = KcalColors.Divider,
                start = Offset(padL, padT + chartH * t),
                end = Offset(padL + chartW, padT + chartH * t),
                strokeWidth = 0.5.dp.toPx(),
            )
        }

        // ── 권장 칼로리 점선 라인 ────────────────────────────────────────────
        if (recommendedKcal != null) {
            val yRec = yPos(recommendedKcal.toFloat())
            drawLine(
                color = KcalColors.Warning,
                start = Offset(padL, yRec),
                end = Offset(padL + chartW, yRec),
                strokeWidth = 1.2.dp.toPx(),
                pathEffect =
                    PathEffect.dashPathEffect(
                        intervals = floatArrayOf(8.dp.toPx(), 6.dp.toPx()),
                        phase = 0f,
                    ),
            )
            val recLabel = textMeasurer.measure(recommendedLabelText, recommendedLabelStyle)
            drawText(
                textLayoutResult = recLabel,
                topLeft =
                    Offset(
                        x = padL + 4.dp.toPx(),
                        y = yRec - recLabel.size.height - 2.dp.toPx(),
                    ),
            )
        }

        // ── 그라디언트 채우기 ─────────────────────────────────────────────────
        val fillPath =
            Path().apply {
                moveTo(xPos(0), yPos(values[0]))
                for (i in 1 until values.size) {
                    val cx = (xPos(i - 1) + xPos(i)) / 2f
                    cubicTo(cx, yPos(values[i - 1]), cx, yPos(values[i]), xPos(i), yPos(values[i]))
                }
                lineTo(xPos(values.size - 1), padT + chartH)
                lineTo(padL, padT + chartH)
                close()
            }
        drawPath(
            path = fillPath,
            brush =
                Brush.verticalGradient(
                    colors = listOf(KcalColors.AccentGreen.copy(alpha = 0.18f), Color.Transparent),
                    startY = padT,
                    endY = padT + chartH,
                ),
        )

        // ── 라인 ─────────────────────────────────────────────────────────────
        val linePath =
            Path().apply {
                moveTo(xPos(0), yPos(values[0]))
                for (i in 1 until values.size) {
                    val cx = (xPos(i - 1) + xPos(i)) / 2f
                    cubicTo(cx, yPos(values[i - 1]), cx, yPos(values[i]), xPos(i), yPos(values[i]))
                }
            }
        drawPath(
            path = linePath,
            color = KcalColors.AccentGreen,
            style =
                Stroke(
                    width = 2.dp.toPx(),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                ),
        )

        // ── 데이터 포인트 점 ─────────────────────────────────────────────────
        values.forEachIndexed { i, v ->
            val center = Offset(xPos(i), yPos(v))
            drawCircle(color = Color.White, radius = 3.dp.toPx(), center = center)
            drawCircle(
                color = KcalColors.AccentGreen,
                radius = 3.dp.toPx(),
                center = center,
                style = Stroke(width = 1.5.dp.toPx()),
            )
        }

        // ── Y축 레이블 ───────────────────────────────────────────────────────
        val topVal = (maxVal / 100).toInt() * 100
        val midVal = ((maxVal + minVal) / 2f / 100).toInt() * 100

        val topText = textMeasurer.measure("%,d".format(topVal), yLabelStyle)
        drawText(
            textLayoutResult = topText,
            topLeft = Offset(padL - topText.size.width - 3.dp.toPx(), padT),
        )
        val midText = textMeasurer.measure("%,d".format(midVal), yLabelStyle)
        drawText(
            textLayoutResult = midText,
            topLeft =
                Offset(
                    x = padL - midText.size.width - 3.dp.toPx(),
                    y = padT + chartH / 2f - midText.size.height / 2f,
                ),
        )

        // ── X축 레이블 ───────────────────────────────────────────────────────
        val xStep = if (labels.size > 8) 2 else 1
        labels.forEachIndexed { i, label ->
            if (i % xStep == 0) {
                val measured = textMeasurer.measure(label, xLabelStyle)
                drawText(
                    textLayoutResult = measured,
                    topLeft =
                        Offset(
                            x = xPos(i) - measured.size.width / 2f,
                            y = size.height - padB + 6.dp.toPx(),
                        ),
                )
            }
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
        )
    }
}
