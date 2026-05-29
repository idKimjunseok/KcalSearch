package com.black.kcalsearch.ui.screen

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.black.kcalsearch.domain.model.CalorieResult
import com.black.kcalsearch.domain.model.DetectedFoodItem
import com.black.kcalsearch.domain.model.MealType
import com.black.kcalsearch.ui.R
import com.black.kcalsearch.ui.state.UiState
import com.black.kcalsearch.ui.viewmodel.BakingViewModel
import com.black.kcalsearch.ui.viewmodel.MeasureViewModel
import com.black.kcalsearch.ui.viewmodel.SaveState
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

// ─── Design tokens ────────────────────────────────────────────────────────────

private val MsBgGray        = Color(0xFFF5F5F5)
private val MsCardWhite     = Color.White
private val MsAccentGreen   = Color(0xFF1D9E75)
private val MsTextPrimary   = Color(0xFF1A1A1A)
private val MsTextSecondary = Color(0xFF9E9E9E)
private val MsErrorBg       = Color(0xFFFFF0EC)
private val MsErrorRed      = Color(0xFFD85A30)
private val MsTrackGray     = Color(0xFFEEEEEE)
private val MsProteinBlue   = Color(0xFF378ADD)
private val MsCarbsOrange   = Color(0xFFEF9F27)
private val MsFatRed        = Color(0xFFD85A30)
private val MsDivider       = Color(0xFFEBEBEB)
private val MsChipSelected  = Color(0xFFE8F5EE)

private val dateFormatter = DateTimeFormatter.ofPattern("yyyy년 MM월 dd일 (E)")

// ─── Screen ───────────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MeasureScreen(
    bakingVm:  BakingViewModel  = hiltViewModel(),
    measureVm: MeasureViewModel = hiltViewModel(),
) {
    val uiState       by bakingVm.uiState.collectAsStateWithLifecycle()
    val analyzeResult by bakingVm.analyzeResult.collectAsStateWithLifecycle()
    val saveState     by measureVm.saveState.collectAsStateWithLifecycle()

    val hasResult = analyzeResult != null && uiState is UiState.Success

    var selectedUri   by remember { mutableStateOf<Uri?>(null) }
    var selectedMeal  by remember { mutableStateOf(MealType.BREAKFAST) }
    var selectedDate  by remember { mutableStateOf(LocalDate.now()) }
    var showDatePicker by remember { mutableStateOf(false) }

    // 저장 성공 시 1.5초 후 초기 화면으로 완전 초기화
    LaunchedEffect(saveState) {
        if (saveState is SaveState.Success) {
            kotlinx.coroutines.delay(1_500)
            selectedUri  = null          // 선택된 이미지 제거
            bakingVm.resetState()        // 분석 결과 + uiState 초기화
            measureVm.resetSaveState()   // 저장 상태 초기화
        }
    }

    val pickMedia = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri: Uri? ->
        if (uri != null) {
            selectedUri = uri
            bakingVm.resetState()
            measureVm.resetSaveState()
        }
    }

    // ── DatePickerDialog ──────────────────────────────────────────────────────
    if (showDatePicker) {
        val dpState = rememberDatePickerState(
            initialSelectedDateMillis = selectedDate
                .atStartOfDay(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli(),
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    dpState.selectedDateMillis?.let { millis ->
                        selectedDate = Instant.ofEpochMilli(millis)
                            .atZone(ZoneId.systemDefault())
                            .toLocalDate()
                    }
                    showDatePicker = false
                }) { Text("확인") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("취소") }
            },
        ) {
            DatePicker(state = dpState)
        }
    }

    // ── Main layout ───────────────────────────────────────────────────────────
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MsBgGray)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {

        // ── 헤더 ─────────────────────────────────────────────────────────────
        Text(
            text       = "음식 분석",
            fontSize   = 22.sp,
            fontWeight = FontWeight.Bold,
            color      = MsTextPrimary,
            modifier   = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text     = "음식 사진을 선택하면 AI가 칼로리와 영양소를 분석합니다.",
            fontSize = 13.sp,
            color    = MsTextSecondary,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(20.dp))

        // ── 이미지 선택 카드 ──────────────────────────────────────────────────
        Card(
            modifier  = Modifier
                .fillMaxWidth()
                .height(260.dp)
                .clickable {
                    pickMedia.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                    )
                },
            shape     = RoundedCornerShape(20.dp),
            colors    = CardDefaults.cardColors(containerColor = MsCardWhite),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        ) {
            if (selectedUri != null) {
                AsyncImage(
                    model              = selectedUri,
                    contentDescription = "선택된 음식 이미지",
                    contentScale       = ContentScale.Crop,
                    modifier           = Modifier.fillMaxSize(),
                )
            } else {
                Column(
                    modifier            = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Box(
                        modifier         = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFFE8F5EE)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Image(
                            painter            = painterResource(R.drawable.ic_nav_measure),
                            contentDescription = null,
                            modifier           = Modifier.size(36.dp),
                            colorFilter        = ColorFilter.tint(MsAccentGreen),
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Text("사진을 선택해 주세요", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = MsTextPrimary)
                    Spacer(Modifier.height(4.dp))
                    Text("탭하여 갤러리에서 불러오기", fontSize = 13.sp, color = MsTextSecondary)
                }
            }
        }

        if (selectedUri != null) {
            Spacer(Modifier.height(8.dp))
            Text(
                text       = "다른 사진 선택",
                fontSize   = 13.sp,
                color      = MsAccentGreen,
                fontWeight = FontWeight.Medium,
                modifier   = Modifier.clickable {
                    pickMedia.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                    )
                },
            )
        }

        Spacer(Modifier.height(20.dp))

        // ── 이미지 분석하기 버튼 — 결과가 있으면 숨김 ─────────────────────────
        if (!hasResult) {
            Button(
                onClick  = { selectedUri?.let { bakingVm.analyzeFoodFromUri(it.toString()) } },
                enabled  = selectedUri != null && uiState !is UiState.Loading,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape    = RoundedCornerShape(14.dp),
                colors   = ButtonDefaults.buttonColors(
                    containerColor         = MsAccentGreen,
                    disabledContainerColor = MsTrackGray,
                ),
            ) {
                if (uiState is UiState.Loading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
                    Spacer(Modifier.width(10.dp))
                    Text("분석 중...", fontSize = 16.sp, color = Color.White)
                } else {
                    Text("이미지 분석하기", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            Spacer(Modifier.height(24.dp))
        }

        // ── 에러 ─────────────────────────────────────────────────────────────
        if (uiState is UiState.Error) {
            AnalysisErrorCard((uiState as UiState.Error).errorMessage)
            Spacer(Modifier.height(24.dp))
        }

        // ── 분석 결과 + 저장 영역 ─────────────────────────────────────────────
        if (hasResult && analyzeResult != null) {
            AnalysisResultCard(analyzeResult!!)
            Spacer(Modifier.height(16.dp))

            // 식사 타입 선택
            MealTypeSelector(
                selected  = selectedMeal,
                onSelect  = { selectedMeal = it },
            )
            Spacer(Modifier.height(12.dp))

            // 날짜 선택
            DateSelector(
                date    = selectedDate,
                onClick = { showDatePicker = true },
            )
            Spacer(Modifier.height(20.dp))

            // 저장하기 버튼
            SaveButton(
                saveState = saveState,
                onSave    = {
                    measureVm.save(
                        items    = analyzeResult!!.items,
                        mealType = selectedMeal,
                        year     = selectedDate.year,
                        month    = selectedDate.monthValue,
                        day      = selectedDate.dayOfMonth,
                    )
                },
            )
            Spacer(Modifier.height(24.dp))
        }
    }
}

// ─── 분석 결과 카드 ───────────────────────────────────────────────────────────

@Composable
private fun AnalysisResultCard(result: CalorieResult) {
    val proteinG = result.items.sumOf { it.macros.proteinG.toDouble() }.toFloat()
    val carbsG   = result.items.sumOf { it.macros.carbohydrateG.toDouble() }.toFloat()
    val fatG     = result.items.sumOf { it.macros.fatG.toDouble() }.toFloat()
    val maxG     = maxOf(proteinG, carbsG, fatG).coerceAtLeast(1f)

    Card(
        modifier  = Modifier.fillMaxWidth(),
        shape     = RoundedCornerShape(20.dp),
        colors    = CardDefaults.cardColors(containerColor = MsCardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(modifier = Modifier.padding(20.dp)) {

            result.items.forEachIndexed { idx, item ->
                FoodItemRow(item)
                if (idx < result.items.lastIndex) {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = MsDivider, thickness = 0.5.dp)
                }
            }

            if (result.items.isNotEmpty()) {
                Spacer(Modifier.height(16.dp))
                HorizontalDivider(color = MsDivider, thickness = 1.dp)
                Spacer(Modifier.height(16.dp))
            }

            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.CenterVertically,
            ) {
                Text("총 칼로리", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = MsTextPrimary)
                Text("${result.totalCaloriesKcal.roundToInt()} kcal", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MsAccentGreen)
            }

            Spacer(Modifier.height(20.dp))
            Text("영양소 섭취", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = MsTextSecondary)
            Spacer(Modifier.height(12.dp))

            MacroRow("단백질",   proteinG, maxG, MsProteinBlue)
            Spacer(Modifier.height(10.dp))
            MacroRow("탄수화물", carbsG,   maxG, MsCarbsOrange)
            Spacer(Modifier.height(10.dp))
            MacroRow("지방",     fatG,     maxG, MsFatRed)
        }
    }
}

// ─── 식사 타입 선택 ───────────────────────────────────────────────────────────

@Composable
private fun MealTypeSelector(selected: MealType, onSelect: (MealType) -> Unit) {
    Card(
        modifier  = Modifier.fillMaxWidth(),
        shape     = RoundedCornerShape(20.dp),
        colors    = CardDefaults.cardColors(containerColor = MsCardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
            Text("식사 구분", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = MsTextSecondary)
            Spacer(Modifier.height(12.dp))
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                MealType.entries.forEach { meal ->
                    val isSelected = meal == selected
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) MsChipSelected else MsBgGray)
                            .border(
                                width = if (isSelected) 1.5.dp else 0.dp,
                                color = if (isSelected) MsAccentGreen else Color.Transparent,
                                shape = RoundedCornerShape(12.dp),
                            )
                            .clickable { onSelect(meal) }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text       = meal.displayName,
                            fontSize   = 14.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color      = if (isSelected) MsAccentGreen else MsTextSecondary,
                        )
                    }
                }
            }
        }
    }
}

// ─── 날짜 선택 ────────────────────────────────────────────────────────────────

@Composable
private fun DateSelector(date: LocalDate, onClick: () -> Unit) {
    Card(
        modifier  = Modifier.fillMaxWidth(),
        shape     = RoundedCornerShape(20.dp),
        colors    = CardDefaults.cardColors(containerColor = MsCardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Row(
            modifier              = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment     = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                Text("날짜", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = MsTextSecondary)
                Spacer(Modifier.height(4.dp))
                Text(
                    text       = date.format(dateFormatter),
                    fontSize   = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color      = MsTextPrimary,
                )
            }
            Text("변경 >", fontSize = 13.sp, color = MsAccentGreen, fontWeight = FontWeight.Medium)
        }
    }
}

// ─── 저장하기 버튼 ────────────────────────────────────────────────────────────

@Composable
private fun SaveButton(saveState: SaveState, onSave: () -> Unit) {
    when (saveState) {
        is SaveState.Success -> {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF4CAF50)),
                contentAlignment = Alignment.Center,
            ) {
                Text("저장 완료!", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
            }
        }
        is SaveState.Error -> {
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MsErrorRed)
                        .clickable(onClick = onSave),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("다시 시도", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                }
                Spacer(Modifier.height(6.dp))
                Text(saveState.message, fontSize = 12.sp, color = MsErrorRed, modifier = Modifier.fillMaxWidth())
            }
        }
        else -> {
            Button(
                onClick  = onSave,
                enabled  = saveState !is SaveState.Saving,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape    = RoundedCornerShape(14.dp),
                colors   = ButtonDefaults.buttonColors(
                    containerColor         = MsAccentGreen,
                    disabledContainerColor = MsTrackGray,
                ),
            ) {
                if (saveState is SaveState.Saving) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
                    Spacer(Modifier.width(10.dp))
                    Text("저장 중...", fontSize = 16.sp, color = Color.White)
                } else {
                    Text("저장하기", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

// ─── 공통 컴포넌트 ────────────────────────────────────────────────────────────

@Composable
private fun FoodItemRow(item: DetectedFoodItem) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
            Text(item.foodName, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = MsTextPrimary)
            if (item.portionDescription.isNotBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(item.portionDescription, fontSize = 12.sp, color = MsTextSecondary)
            }
        }
        Text("${item.caloriesKcal.roundToInt()} kcal", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MsTextPrimary)
    }
}

@Composable
private fun MacroRow(label: String, valueG: Float, maxG: Float, color: Color) {
    val progress = (valueG / maxG).coerceIn(0f, 1f)
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(8.dp))
        Text(label, fontSize = 13.sp, color = MsTextPrimary, modifier = Modifier.width(56.dp))
        Spacer(Modifier.width(8.dp))
        MsLinearProgressBar(progress = progress, color = color, modifier = Modifier.weight(1f))
        Spacer(Modifier.width(10.dp))
        Text("${valueG.roundToInt()}g", fontSize = 13.sp, color = MsTextSecondary)
    }
}

@Composable
private fun MsLinearProgressBar(progress: Float, color: Color, modifier: Modifier = Modifier, height: Dp = 8.dp) {
    Canvas(modifier = modifier.height(height)) {
        val r = size.height / 2
        drawRoundRect(color = MsTrackGray, size = size, cornerRadius = CornerRadius(r))
        if (progress > 0f) drawRoundRect(color = color, size = Size(size.width * progress, size.height), cornerRadius = CornerRadius(r))
    }
}

@Composable
private fun AnalysisErrorCard(message: String) {
    Card(
        modifier  = Modifier.fillMaxWidth(),
        shape     = RoundedCornerShape(20.dp),
        colors    = CardDefaults.cardColors(containerColor = MsErrorBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text("분석 실패", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MsErrorRed)
            Spacer(Modifier.height(6.dp))
            Text(message, fontSize = 13.sp, color = MsErrorRed, lineHeight = 20.sp)
        }
    }
}
