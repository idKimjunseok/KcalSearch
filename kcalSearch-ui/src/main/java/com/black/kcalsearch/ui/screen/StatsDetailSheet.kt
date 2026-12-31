package com.black.kcalsearch.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.black.kcalsearch.domain.model.MealType
import com.black.kcalsearch.resources.R
import com.black.kcalsearch.ui.model.labelRes
import com.black.kcalsearch.ui.theme.KcalColors
import com.black.kcalsearch.ui.theme.KcalSearchTheme
import com.black.kcalsearch.ui.viewmodel.StatsDetailDay
import com.black.kcalsearch.ui.viewmodel.StatsDetailFood
import com.black.kcalsearch.ui.viewmodel.StatsDetailMeal
import com.black.kcalsearch.ui.viewmodel.StatsDetailUiState
import kotlinx.collections.immutable.persistentListOf
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsDetailSheet(
    detail: StatsDetailUiState,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = KcalColors.Surface,
        modifier = modifier,
    ) {
        StatsDetailContent(detail = detail)
    }
}

@Composable
private fun StatsDetailContent(
    detail: StatsDetailUiState,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        LabelWithKcal(
            label = detail.title,
            kcal = detail.totalKcal,
            fontSize = 18,
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 14.dp),
        )
        HorizontalDivider(color = KcalColors.Divider, thickness = 1.dp)
        LazyColumn(
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            items(detail.days, key = { it.date.toEpochDay() }) { day ->
                // 하루만 볼 때는 제목이 이미 날짜와 합계를 보여준다.
                DetailDay(day = day, showHeader = detail.days.size > 1)
            }
        }
    }
}

@Composable
private fun DetailDay(
    day: StatsDetailDay,
    showHeader: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (showHeader) {
            val pattern = stringResource(R.string.date_pattern_month_day_weekday_short)
            val formatter =
                remember(pattern) { DateTimeFormatter.ofPattern(pattern, Locale.getDefault()) }
            LabelWithKcal(label = day.date.format(formatter), kcal = day.kcal, fontSize = 15)
        }
        day.meals.forEach { meal -> DetailMeal(meal = meal) }
    }
}

@Composable
private fun DetailMeal(
    meal: StatsDetailMeal,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier.fillMaxWidth()) {
        Text(
            text = stringResource(meal.mealType.labelRes()),
            fontSize = 13.sp,
            lineHeight = 20.sp,
            color = KcalColors.TextSecondary,
            modifier = Modifier.width(72.dp),
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            meal.foods.forEach { food ->
                Row {
                    Text(
                        text = food.name,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        color = KcalColors.TextPrimary,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = stringResource(R.string.kcal_format, food.kcal),
                        fontSize = 13.sp,
                        lineHeight = 20.sp,
                        color = KcalColors.TextSecondary,
                    )
                }
            }
        }
    }
}

@Composable
private fun LabelWithKcal(
    label: String,
    kcal: Int,
    fontSize: Int,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier.fillMaxWidth()) {
        Text(
            text = label,
            fontSize = fontSize.sp,
            fontWeight = FontWeight.SemiBold,
            color = KcalColors.TextPrimary,
            modifier = Modifier.weight(1f).alignByBaseline(),
        )
        Text(
            text = stringResource(R.string.kcal_format, kcal),
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = KcalColors.AccentGreen,
            modifier = Modifier.alignByBaseline(),
        )
    }
}

// ─── Preview ──────────────────────────────────────────────────────────────────

@Preview(showBackground = true, locale = "ko")
@Composable
private fun StatsDetailContentPreview() {
    val meals =
        persistentListOf(
            StatsDetailMeal(
                mealType = MealType.BREAKFAST,
                foods = persistentListOf(StatsDetailFood("토스트", 320), StatsDetailFood("우유", 130)),
            ),
            StatsDetailMeal(
                mealType = MealType.DINNER,
                foods = persistentListOf(StatsDetailFood("김치찌개", 450)),
            ),
        )
    KcalSearchTheme {
        StatsDetailContent(
            detail =
                StatsDetailUiState(
                    title = "1월 1주차",
                    totalKcal = 1800,
                    days =
                        persistentListOf(
                            StatsDetailDay(LocalDate.of(2026, 1, 5), kcal = 900, meals = meals),
                            StatsDetailDay(LocalDate.of(2026, 1, 6), kcal = 900, meals = meals),
                        ),
                ),
            modifier = Modifier.padding(top = 24.dp),
        )
    }
}
