package com.black.kcalsearch.ui.screen

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.black.kcalsearch.domain.model.FoodRecord
import com.black.kcalsearch.domain.model.MealType
import com.black.kcalsearch.ui.model.labelRes
import com.black.kcalsearch.resources.R
import com.black.kcalsearch.ui.theme.KcalColors
import com.black.kcalsearch.ui.theme.KcalSearchTheme
import com.black.kcalsearch.ui.util.OnResume
import com.black.kcalsearch.ui.viewmodel.MealSection
import com.black.kcalsearch.ui.viewmodel.RecordUiState
import com.black.kcalsearch.ui.viewmodel.RecordViewModel
import kotlin.math.roundToInt

private val MealType.icon get() =
    when (this) {
        MealType.BREAKFAST -> "🌅"
        MealType.LUNCH -> "☀️"
        MealType.DINNER -> "🌙"
        MealType.SNACK -> "🍌"
    }

// ─── Screen ───────────────────────────────────────────────────────────────────

@Composable
fun RecordScreen(
    viewModel: RecordViewModel = hiltViewModel(),
    onNavigateToMeasure: () -> Unit = {},
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    OnResume { viewModel.refreshToday() }

    RecordContent(
        uiState = uiState,
        onNavigateToMeasure = onNavigateToMeasure,
    )
}

@Composable
private fun RecordContent(
    uiState: RecordUiState,
    onNavigateToMeasure: () -> Unit,
) {
    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .background(KcalColors.BgPage)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 20.dp),
    ) {
        DateHeader(label = uiState.todayLabel)
        Spacer(Modifier.height(16.dp))

        uiState.meals.forEach { section ->
            MealCard(
                section = section,
                onNavigateToMeasure = onNavigateToMeasure,
                onEditClick = { /* 추후 개발 */ },
            )
            Spacer(Modifier.height(12.dp))
        }

        SummaryCard(
            totalCalories = uiState.grandTotalCalories,
            totalCarbs = uiState.grandTotalCarbs,
            totalFat = uiState.grandTotalFat,
            totalProtein = uiState.grandTotalProtein,
        )
        Spacer(Modifier.height(24.dp))
    }
}

// ─── 날짜 헤더 ────────────────────────────────────────────────────────────────

@Composable
private fun DateHeader(label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(text = stringResource(R.string.home_today_short), fontSize = 22.sp, fontWeight = FontWeight.Bold, color = KcalColors.TextPrimary)
        if (label.isNotEmpty()) {
            Spacer(Modifier.width(8.dp))
            Text(text = "· $label", fontSize = 15.sp, color = KcalColors.TextTertiary)
        }
    }
}

// ─── 식사 카드 ────────────────────────────────────────────────────────────────

@Composable
private fun MealCard(
    section: MealSection,
    onNavigateToMeasure: () -> Unit,
    onEditClick: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = KcalColors.Surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
            // ── 식사 헤더 ─────────────────────────────────────────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // 식사 타입 이름
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(section.mealType.icon, fontSize = 18.sp)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(section.mealType.labelRes()),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = KcalColors.TextPrimary,
                    )
                }

                // 오른쪽: 기록 있으면 [수정 | kcal], 없으면 아무것도 없음
                if (section.items.isNotEmpty()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = stringResource(R.string.common_edit),
                            fontSize = 13.sp,
                            color = KcalColors.TextTertiary,
                            modifier = Modifier.clickable(onClick = onEditClick),
                        )
                        Spacer(Modifier.width(10.dp))
                        Box(modifier = Modifier.width(1.dp).height(12.dp).background(KcalColors.Border))
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = stringResource(R.string.record_section_kcal_format, section.totalCalories),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = KcalColors.AccentGreen,
                        )
                    }
                }
            }

            // ── 내용 영역 ─────────────────────────────────────────────────────
            if (section.items.isEmpty()) {
                // 빈 상태: 안내 문구 + 측정하기 버튼
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = stringResource(R.string.home_no_records),
                        fontSize = 13.sp,
                        color = KcalColors.TextTertiary,
                    )
                    MeasureButton(onClick = onNavigateToMeasure)
                }
            } else {
                // 기록 있음: 음식 목록 + 영양소 소계
                Spacer(Modifier.height(12.dp))
                section.items.forEachIndexed { idx, record ->
                    FoodRecordRow(record)
                    if (idx < section.items.lastIndex) {
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 8.dp),
                            color = KcalColors.Border,
                            thickness = 0.5.dp,
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                HorizontalDivider(color = KcalColors.Border, thickness = 1.dp)
                Spacer(Modifier.height(10.dp))
                NutrientSummaryRow(
                    carbs = section.totalCarbs,
                    fat = section.totalFat,
                    protein = section.totalProtein,
                )
            }
        }
    }
}

// ─── 측정하기 버튼 (빈 상태에 표시) ─────────────────────────────────────────

@Composable
private fun MeasureButton(onClick: () -> Unit) {
    Box(
        modifier =
            Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(KcalColors.AccentGreenLight)
                .border(width = 1.dp, color = KcalColors.AccentGreen, shape = RoundedCornerShape(10.dp))
                .clickable(onClick = onClick)
                .padding(horizontal = 12.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(R.string.measure_start_button),
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = KcalColors.AccentGreen,
        )
    }
}

// ─── 음식 기록 행 ─────────────────────────────────────────────────────────────

@Composable
private fun FoodRecordRow(record: FoodRecord) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = record.foodName,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = KcalColors.TextPrimary,
            )
            Spacer(Modifier.height(3.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NutrientBadge(stringResource(R.string.nutrition_carbs), record.carbohydrate, KcalColors.MacroCarbs)
                NutrientBadge(stringResource(R.string.nutrition_protein), record.protein, KcalColors.MacroProtein)
                NutrientBadge(stringResource(R.string.nutrition_fat), record.fat, KcalColors.MacroFat)
            }
        }
        Text(text = stringResource(R.string.record_section_kcal_format, record.calories), fontSize = 13.sp, color = KcalColors.TextTertiary)
    }
}

// ─── 영양소 뱃지 ─────────────────────────────────────────────────────────────

@Composable
private fun NutrientBadge(
    label: String,
    value: Float,
    color: Color,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(3.dp))
        Text(text = "$label ${value.roundToInt()}g", fontSize = 11.sp, color = KcalColors.TextTertiary)
    }
}

// ─── 식사 영양소 합계 ─────────────────────────────────────────────────────────

@Composable
private fun NutrientSummaryRow(
    carbs: Float,
    fat: Float,
    protein: Float,
) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        NutrientSummaryItem(stringResource(R.string.nutrition_carbs), carbs, KcalColors.MacroCarbs, Modifier.weight(1f))
        NutrientSummaryItem(stringResource(R.string.nutrition_protein), protein, KcalColors.MacroProtein, Modifier.weight(1f))
        NutrientSummaryItem(stringResource(R.string.nutrition_fat), fat, KcalColors.MacroFat, Modifier.weight(1f))
    }
}

@Composable
private fun NutrientSummaryItem(
    label: String,
    value: Float,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, fontSize = 11.sp, color = KcalColors.TextTertiary)
        Spacer(Modifier.height(2.dp))
        Text(text = "${value.roundToInt()}g", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = color)
    }
}

// ─── 총 섭취 요약 카드 ────────────────────────────────────────────────────────

@Composable
private fun SummaryCard(
    totalCalories: Int,
    totalCarbs: Float,
    totalFat: Float,
    totalProtein: Float,
) {
    val maxG = maxOf(totalCarbs, totalFat, totalProtein).coerceAtLeast(1f)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = KcalColors.Surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
            Text(text = stringResource(R.string.home_today_total), fontSize = 15.sp, fontWeight = FontWeight.Bold, color = KcalColors.TextPrimary)
            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                Text(text = "$totalCalories", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = KcalColors.AccentGreen)
                Text(
                    text = stringResource(R.string.kcal_unit),
                    fontSize = 15.sp,
                    color = KcalColors.TextTertiary,
                    modifier = Modifier.padding(bottom = 4.dp),
                )
            }

            Spacer(Modifier.height(16.dp))
            HorizontalDivider(color = KcalColors.Border, thickness = 0.5.dp)
            Spacer(Modifier.height(16.dp))

            Text(text = stringResource(R.string.home_nutrients), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = KcalColors.TextTertiary)
            Spacer(Modifier.height(12.dp))

            SummaryMacroRow(stringResource(R.string.nutrition_protein), totalProtein, maxG, KcalColors.MacroProtein)
            Spacer(Modifier.height(10.dp))
            SummaryMacroRow(stringResource(R.string.nutrition_carbs), totalCarbs, maxG, KcalColors.MacroCarbs)
            Spacer(Modifier.height(10.dp))
            SummaryMacroRow(stringResource(R.string.nutrition_fat), totalFat, maxG, KcalColors.MacroFat)
        }
    }
}

@Composable
private fun SummaryMacroRow(
    label: String,
    valueG: Float,
    maxG: Float,
    color: Color,
) {
    val progress = (valueG / maxG).coerceIn(0f, 1f)
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(8.dp))
        Text(label, fontSize = 13.sp, color = KcalColors.TextPrimary, modifier = Modifier.width(56.dp))
        Spacer(Modifier.width(8.dp))
        Canvas(modifier = Modifier.weight(1f).height(8.dp)) {
            val r = size.height / 2
            drawRoundRect(color = KcalColors.Track, size = size, cornerRadius = CornerRadius(r))
            if (progress > 0f) {
                drawRoundRect(
                    color = color,
                    size = Size(size.width * progress, size.height),
                    cornerRadius = CornerRadius(r),
                )
            }
        }
        Spacer(Modifier.width(10.dp))
        Text("${valueG.roundToInt()}g", fontSize = 13.sp, color = KcalColors.TextTertiary)
    }
}

// ─── Preview ──────────────────────────────────────────────────────────────────

@Preview(showBackground = true, heightDp = 1000, locale = "ko")
@Composable
private fun RecordContentPreview() {
    val breakfast =
        FoodRecord(
            id = 1,
            mealType = MealType.BREAKFAST,
            foodName = "토스트",
            calories = 420,
            fat = 14f,
            carbohydrate = 55f,
            protein = 16f,
            year = 2026,
            month = 1,
            day = 7,
        )
    KcalSearchTheme {
        RecordContent(
            uiState =
                RecordUiState(
                    todayLabel = "1월 7일 (수)",
                    meals =
                        MealType.entries.map { mealType ->
                            val hasRecord = mealType == MealType.BREAKFAST
                            MealSection(
                                mealType = mealType,
                                items = if (hasRecord) listOf(breakfast) else emptyList(),
                                totalCalories = if (hasRecord) breakfast.calories else 0,
                                totalCarbs = if (hasRecord) breakfast.carbohydrate else 0f,
                                totalFat = if (hasRecord) breakfast.fat else 0f,
                                totalProtein = if (hasRecord) breakfast.protein else 0f,
                            )
                        },
                    grandTotalCalories = breakfast.calories,
                    grandTotalCarbs = breakfast.carbohydrate,
                    grandTotalFat = breakfast.fat,
                    grandTotalProtein = breakfast.protein,
                ),
            onNavigateToMeasure = {},
        )
    }
}
