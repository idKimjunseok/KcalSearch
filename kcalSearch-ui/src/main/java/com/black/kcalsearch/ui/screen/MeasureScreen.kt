package com.black.kcalsearch.ui.screen

import android.app.Activity
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.black.kcalsearch.domain.model.CalorieResult
import com.black.kcalsearch.domain.model.DetectedFoodItem
import com.black.kcalsearch.domain.model.Macros
import com.black.kcalsearch.domain.model.MealType
import com.black.kcalsearch.ui.model.labelRes
import com.black.kcalsearch.resources.R
import com.black.kcalsearch.ui.state.UiState
import com.black.kcalsearch.ui.theme.KcalColors
import com.black.kcalsearch.ui.theme.KcalSearchTheme
import com.black.kcalsearch.ui.util.OnResume
import com.black.kcalsearch.ui.viewmodel.BakingViewModel
import com.black.kcalsearch.ui.viewmodel.MeasureViewModel
import com.black.kcalsearch.ui.viewmodel.SaveState
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

// ─── Design tokens ────────────────────────────────────────────────────────────

// 저장할 AI 분석 결과 선택
private enum class AiSource { GEMINI, CLAUDE }

// ─── Screen ───────────────────────────────────────────────────────────────────

@Composable
fun MeasureScreen(
    initialUri: Uri? = null,
    initialTextMode: Boolean = false,
    initialMeal: MealType? = null,
    bakingVm: BakingViewModel = hiltViewModel(),
    measureVm: MeasureViewModel = hiltViewModel(),
) {
    val uiState by bakingVm.uiState.collectAsStateWithLifecycle()
    val analyzeResult by bakingVm.analyzeResult.collectAsStateWithLifecycle()
    val saveState by measureVm.saveState.collectAsStateWithLifecycle()
    val replaceRequest by measureVm.replaceRequest.collectAsStateWithLifecycle()
    val context = LocalContext.current

    MeasureContent(
        uiState = uiState,
        analyzeResult = analyzeResult,
        saveState = saveState,
        initialUri = initialUri,
        initialTextMode = initialTextMode,
        initialMeal = initialMeal,
        onReset = {
            bakingVm.resetState()
            measureVm.resetSaveState()
        },
        onAnalyzeImage = { uri ->
            bakingVm.analyzeFoodFromUri(uri.toString())
            // 분석 응답을 기다리는 동안 전면 광고 노출
            (context as? Activity)?.let { activity ->
                measureVm.showAnalysisWaitAd(activity)
            }
        },
        onSearchText = bakingVm::analyzeFoodFromText,
        onSave = { source, mealType, date, imageUri, replaceExisting ->
            analyzeResult?.let { result ->
                measureVm.save(
                    items =
                        when (source) {
                            AiSource.GEMINI -> result.geminiItems
                            AiSource.CLAUDE -> result.claudeItems
                        },
                    mealType = mealType,
                    date = date,
                    imageUri = imageUri?.toString(),
                    replaceExisting = replaceExisting,
                )
            }
        },
    )

    replaceRequest?.let { request ->
        ReplaceRecordsDialog(
            mealType = request.mealType,
            existingCount = request.existingCount,
            onConfirm = measureVm::confirmReplace,
            onDismiss = measureVm::cancelReplace,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MeasureContent(
    uiState: UiState,
    analyzeResult: CalorieResult?,
    saveState: SaveState,
    onReset: () -> Unit,
    onAnalyzeImage: (Uri) -> Unit,
    onSearchText: (String) -> Unit,
    onSave: (AiSource, MealType, LocalDate, Uri?, Boolean) -> Unit,
    initialUri: Uri? = null,
    initialTextMode: Boolean = false,
    initialMeal: MealType? = null,
) {
    // 이미지·URI 분석 성공 후 결과가 있으면 true (텍스트 재검색 중에도 이전 결과 유지)
    val hasResult = analyzeResult != null

    // 200 응답이지만 Gemini/Claude 모두 음식을 찾지 못한 경우
    // (예: "이미지에서 음식을 찾을 수 없습니다...") — 결과 카드 대신 안내 메시지를 보여준다.
    val noFoodFound =
        analyzeResult?.let { it.geminiItems.isEmpty() && it.claudeItems.isEmpty() } == true

    var selectedUri by remember { mutableStateOf<Uri?>(initialUri) }

    // 외부(HomeScreen 측정 옵션 시트)에서 전달된 initialUri가 변경되면 선택 상태 갱신.
    // 분석/저장 상태도 함께 초기화해 새 이미지로 깨끗이 시작.
    LaunchedEffect(initialUri) {
        if (initialUri != null && initialUri != selectedUri) {
            selectedUri = initialUri
            onReset()
        }
    }
    // 기록 탭의 끼니에서 들어온 경우 그 끼니. 저장하면 기존 기록을 교체하며, 한 번 저장한 뒤에는
    // 일반 측정으로 돌아간다.
    var remeasureMeal by rememberSaveable { mutableStateOf(initialMeal) }
    val remeasureDate = rememberSaveable { LocalDate.now() }
    var selectedMeal by remember { mutableStateOf(initialMeal ?: MealType.BREAKFAST) }
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    var lastKnownToday by remember { mutableStateOf(LocalDate.now()) }
    var showDatePicker by remember { mutableStateOf(false) }

    // 백그라운드에서 자정을 넘겨 돌아온 경우, "오늘"을 보고 있던 상태였다면 새 오늘 날짜로 갱신
    OnResume {
        val now = LocalDate.now()
        if (now != lastKnownToday) {
            if (remeasureMeal == null && selectedDate == lastKnownToday) {
                selectedDate = now
            }
            lastKnownToday = now
        }
    }
    var selectedAi by remember { mutableStateOf(AiSource.GEMINI) }
    var textQuery by remember { mutableStateOf("") }

    // 분석 결과 도착 시 결과가 있는 AI를 자동 선택 (Gemini 우선)
    LaunchedEffect(analyzeResult) {
        analyzeResult?.let { result ->
            selectedAi =
                when {
                    result.geminiItems.isNotEmpty() -> AiSource.GEMINI
                    result.claudeItems.isNotEmpty() -> AiSource.CLAUDE
                    else -> AiSource.GEMINI
                }
        }
    }

    // 저장 성공 시 1.5초 후 초기 화면으로 완전 초기화
    LaunchedEffect(saveState) {
        if (saveState is SaveState.Success) {
            kotlinx.coroutines.delay(1_500)
            selectedUri = null // 선택된 이미지 제거
            remeasureMeal = null
            onReset() // 분석 결과 + uiState + 저장 상태 초기화
        }
    }

    val pickMedia =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.PickVisualMedia(),
        ) { uri: Uri? ->
            if (uri != null) {
                selectedUri = uri
                onReset()
            }
        }

    // ── DatePickerDialog ──────────────────────────────────────────────────────
    if (showDatePicker) {
        val dpState =
            rememberDatePickerState(
                initialSelectedDateMillis =
                    selectedDate
                        .atStartOfDay(ZoneId.systemDefault())
                        .toInstant()
                        .toEpochMilli(),
            )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    dpState.selectedDateMillis?.let { millis ->
                        selectedDate =
                            Instant
                                .ofEpochMilli(millis)
                                .atZone(ZoneId.systemDefault())
                                .toLocalDate()
                    }
                    showDatePicker = false
                }) { Text(stringResource(R.string.common_confirm)) }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDatePicker = false },
                ) { Text(stringResource(R.string.common_cancel)) }
            },
        ) {
            DatePicker(state = dpState)
        }
    }

    // ── Main layout ───────────────────────────────────────────────────────────
    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .background(KcalColors.BgPage)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // ── 헤더 ─────────────────────────────────────────────────────────────
        Text(
            text = stringResource(R.string.measure_title),
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = KcalColors.TextPrimary,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = stringResource(R.string.measure_description),
            fontSize = 13.sp,
            color = KcalColors.TextTertiary,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(20.dp))

        // 텍스트 검색 모드로 진입한 경우: 결과가 나오기 전까지 이미지 선택/분석 UI를 숨기고
        // 입력 필드를 메인 영역에 자동 포커스로 노출. 결과가 도착하면 아래쪽 hasResult 블록이
        // 자연스럽게 결과 + 재검색 영역을 이어 받는다.
        val isTextEntry = initialTextMode && !hasResult

        if (isTextEntry) {
            TextSearchSection(
                query = textQuery,
                onQueryChange = { textQuery = it },
                isLoading = uiState is UiState.Loading,
                onSearch = { onSearchText(textQuery) },
                showHint = false,
                autoFocus = true,
            )
            Spacer(Modifier.height(24.dp))
        } else {
            // ── 이미지 선택 카드 ──────────────────────────────────────────────────
            Card(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(260.dp)
                        .clickable {
                            pickMedia.launch(
                                PickVisualMediaRequest(
                                    ActivityResultContracts.PickVisualMedia.ImageOnly,
                                ),
                            )
                        },
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = KcalColors.Surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            ) {
                if (selectedUri != null) {
                    AsyncImage(
                        model = selectedUri,
                        contentDescription = stringResource(R.string.measure_selected_image),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Box(
                            modifier =
                                Modifier
                                    .size(72.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(KcalColors.AccentGreenLight),
                            contentAlignment = Alignment.Center,
                        ) {
                            Image(
                                painter = painterResource(R.drawable.ic_nav_measure),
                                contentDescription = null,
                                modifier = Modifier.size(36.dp),
                                colorFilter = ColorFilter.tint(KcalColors.AccentGreen),
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        Text(
                            stringResource(R.string.measure_select_photo),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = KcalColors.TextPrimary,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            stringResource(R.string.measure_choose_photo),
                            fontSize = 13.sp,
                            color = KcalColors.TextTertiary,
                        )
                    }
                }
            }

            if (selectedUri != null) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.measure_choose_another),
                    fontSize = 13.sp,
                    color = KcalColors.AccentGreen,
                    fontWeight = FontWeight.Medium,
                    modifier =
                        Modifier.clickable {
                            pickMedia.launch(
                                PickVisualMediaRequest(
                                    ActivityResultContracts.PickVisualMedia.ImageOnly,
                                ),
                            )
                        },
                )
            }

            Spacer(Modifier.height(20.dp))

            // ── 이미지 분석하기 버튼 — 결과가 있으면 숨김 ─────────────────────────
            if (!hasResult) {
                Button(
                    onClick = { selectedUri?.let(onAnalyzeImage) },
                    enabled = selectedUri != null && uiState !is UiState.Loading,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors =
                        ButtonDefaults.buttonColors(
                            containerColor = KcalColors.AccentGreen,
                            disabledContainerColor = KcalColors.Track,
                        ),
                ) {
                    if (uiState is UiState.Loading) {
                        CircularProgressIndicator(
                            color = Color.White,
                            modifier = Modifier.size(22.dp),
                            strokeWidth = 2.5.dp,
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            stringResource(R.string.measure_analyzing),
                            fontSize = 16.sp,
                            color = Color.White,
                        )
                    } else {
                        Text(
                            stringResource(R.string.measure_analyze_image),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }

        // ── 에러 ─────────────────────────────────────────────────────────────
        if (uiState is UiState.Error) {
            AnalysisErrorCard(
                uiState.errorMessage
                    ?: stringResource(R.string.error_unknown),
            )
            Spacer(Modifier.height(24.dp))
        }

        // ── 음식 미검출 안내 ───────────────────────────────────────────────────
        if (noFoodFound) {
            NoFoodFoundCard(
                message = analyzeResult.message.ifBlank {
                    stringResource(R.string.measure_no_food_found_default)
                },
            )
            Spacer(Modifier.height(24.dp))
        }

        // ── 분석 결과 + 저장 영역 ─────────────────────────────────────────────
        if (hasResult && !noFoodFound) {
            AnalysisResultCard(
                result = analyzeResult,
                selectedAi = selectedAi,
                onAiSelected = { selectedAi = it },
            )
            Spacer(Modifier.height(12.dp))

            // 텍스트 재검색 영역 (결과가 마음에 안들 때)
            TextSearchSection(
                query = textQuery,
                onQueryChange = { textQuery = it },
                isLoading = uiState is UiState.Loading,
                onSearch = { onSearchText(textQuery) },
            )

            Spacer(Modifier.height(16.dp))

            // 식사 타입 선택
            MealTypeSelector(
                selected = selectedMeal,
                onSelect = { selectedMeal = it },
            )
            Spacer(Modifier.height(12.dp))

            // 날짜 선택
            DateSelector(
                date = selectedDate,
                onClick = { showDatePicker = true },
            )
            Spacer(Modifier.height(20.dp))

            // 저장하기 버튼
            SaveButton(
                saveState = saveState,
                onSave = {
                    // 다른 끼니나 날짜로 바꿨다면 그쪽 기존 기록은 건드리지 않고 추가만 한다.
                    val replaceExisting =
                        selectedMeal == remeasureMeal && selectedDate == remeasureDate
                    onSave(selectedAi, selectedMeal, selectedDate, selectedUri, replaceExisting)
                },
            )
            Spacer(Modifier.height(24.dp))
        }
    }
}

// ─── 분석 결과 카드 ───────────────────────────────────────────────────────────

@Composable
private fun AnalysisResultCard(
    result: CalorieResult,
    selectedAi: AiSource,
    onAiSelected: (AiSource) -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = KcalColors.Surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            val showGemini = result.geminiItems.isNotEmpty()
            val showClaude = result.claudeItems.isNotEmpty()

            // ── Gemini 분석 — 결과 없으면 노출하지 않음 ─────────────────────
            if (showGemini) {
                AiSection(
                    title = stringResource(R.string.measure_ai_gemini),
                    items = result.geminiItems,
                    totalKcal = result.geminiTotalCaloriesKcal,
                    titleColor = KcalColors.BrandGemini,
                    isSelected = selectedAi == AiSource.GEMINI,
                    onSelect = { onAiSelected(AiSource.GEMINI) },
                )
            }

            // 구분선: 두 섹션 모두 있을 때만 표시
            if (showGemini && showClaude) {
                Spacer(Modifier.height(16.dp))
                HorizontalDivider(color = KcalColors.Border, thickness = 1.dp)
                Spacer(Modifier.height(16.dp))
            }

            // ── Claude 분석 — 결과 없으면 노출하지 않음 ─────────────────────
            if (showClaude) {
                AiSection(
                    title = stringResource(R.string.measure_ai_claude),
                    items = result.claudeItems,
                    totalKcal = result.claudeTotalCaloriesKcal,
                    titleColor = KcalColors.BrandClaude,
                    isSelected = selectedAi == AiSource.CLAUDE,
                    onSelect = { onAiSelected(AiSource.CLAUDE) },
                )
            }
        }
    }
}

@Composable
private fun AiSection(
    title: String,
    items: List<DetectedFoodItem>,
    totalKcal: Double,
    titleColor: Color,
    isSelected: Boolean,
    onSelect: () -> Unit,
) {
    // 선택된 섹션은 연한 배경 + 테두리로 강조
    val sectionBg = if (isSelected) titleColor.copy(alpha = 0.06f) else Color.Transparent

    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(sectionBg)
                .border(
                    width = if (isSelected) 1.5.dp else 0.dp,
                    color = if (isSelected) titleColor else Color.Transparent,
                    shape = RoundedCornerShape(12.dp),
                ).clickable(onClick = onSelect)
                .padding(12.dp),
    ) {
        // 헤더: 라디오 버튼 + 제목 + 총 칼로리
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioDot(selected = isSelected, color = titleColor)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = titleColor,
                )
            }
            Text(
                text = "${totalKcal.roundToInt()} kcal",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = if (isSelected) titleColor else KcalColors.TextTertiary,
            )
        }

        // 음식 목록
        if (items.isEmpty()) {
            Spacer(Modifier.height(8.dp))
            Text(
                stringResource(R.string.measure_no_result),
                fontSize = 13.sp,
                color = KcalColors.TextTertiary,
            )
        } else {
            Spacer(Modifier.height(10.dp))
            items.forEachIndexed { idx, item ->
                FoodItemRow(item)
                if (idx < items.lastIndex) {
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 8.dp),
                        color = KcalColors.Border,
                        thickness = 0.5.dp,
                    )
                }
            }
        }
    }
}

// 라디오 버튼 (선택 / 미선택)
@Composable
private fun RadioDot(
    selected: Boolean,
    color: Color,
) {
    Box(
        modifier =
            Modifier
                .size(20.dp)
                .clip(CircleShape)
                .border(2.dp, if (selected) color else KcalColors.Chevron, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        if (selected) {
            Box(
                modifier =
                    Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(color),
            )
        }
    }
}

// ─── 식사 타입 선택 ───────────────────────────────────────────────────────────

@Composable
private fun MealTypeSelector(
    selected: MealType,
    onSelect: (MealType) -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = KcalColors.Surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
            Text(
                stringResource(R.string.record_meal_category),
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = KcalColors.TextTertiary,
            )
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                MealType.entries.forEach { meal ->
                    val isSelected = meal == selected
                    Box(
                        modifier =
                            Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isSelected) KcalColors.AccentGreenLight else KcalColors.BgPage,
                                ).border(
                                    width = if (isSelected) 1.5.dp else 0.dp,
                                    color = if (isSelected) KcalColors.AccentGreen else Color.Transparent,
                                    shape = RoundedCornerShape(12.dp),
                                ).clickable { onSelect(meal) }
                                .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = stringResource(meal.labelRes()),
                            fontSize = 14.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) KcalColors.AccentGreen else KcalColors.TextTertiary,
                        )
                    }
                }
            }
        }
    }
}

// ─── 날짜 선택 ────────────────────────────────────────────────────────────────

@Composable
private fun DateSelector(
    date: LocalDate,
    onClick: () -> Unit,
) {
    val datePattern = stringResource(R.string.date_pattern_full_date_weekday)
    val dateFormatter =
        remember(datePattern) { DateTimeFormatter.ofPattern(datePattern, Locale.getDefault()) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = KcalColors.Surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onClick)
                    .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                Text(
                    stringResource(R.string.record_date),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = KcalColors.TextTertiary,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = date.format(dateFormatter),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = KcalColors.TextPrimary,
                )
            }
            Text(
                stringResource(R.string.home_change_chevron),
                fontSize = 13.sp,
                color = KcalColors.AccentGreen,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}

// ─── 저장하기 버튼 ────────────────────────────────────────────────────────────

@Composable
private fun SaveButton(
    saveState: SaveState,
    onSave: () -> Unit,
) {
    when (saveState) {
        is SaveState.Success -> {
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(KcalColors.Success),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    stringResource(R.string.common_save_complete),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                )
            }
        }

        is SaveState.Error -> {
            Column {
                Box(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(KcalColors.Error)
                            .clickable(onClick = onSave),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        stringResource(R.string.common_retry),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = saveState.message ?: stringResource(R.string.error_save_failed_default),
                    fontSize = 12.sp,
                    color = KcalColors.Error,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        else -> {
            Button(
                onClick = onSave,
                enabled = saveState !is SaveState.Saving,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors =
                    ButtonDefaults.buttonColors(
                        containerColor = KcalColors.AccentGreen,
                        disabledContainerColor = KcalColors.Track,
                    ),
            ) {
                if (saveState is SaveState.Saving) {
                    CircularProgressIndicator(
                        color = Color.White,
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.5.dp,
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        stringResource(R.string.common_saving),
                        fontSize = 16.sp,
                        color = Color.White,
                    )
                } else {
                    Text(
                        stringResource(R.string.common_save),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

// ─── 기존 기록 교체 확인 ──────────────────────────────────────────────────────

@Composable
private fun ReplaceRecordsDialog(
    mealType: MealType,
    existingCount: Int,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = KcalColors.Surface,
        title = { Text(stringResource(R.string.measure_replace_title), fontSize = 18.sp) },
        text = {
            Text(
                pluralStringResource(
                    R.plurals.measure_replace_message,
                    existingCount,
                    existingCount,
                    stringResource(mealType.labelRes()),
                ),
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(stringResource(R.string.measure_replace_confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.common_cancel)) }
        },
    )
}

// ─── 공통 컴포넌트 ────────────────────────────────────────────────────────────

@Composable
private fun FoodItemRow(item: DetectedFoodItem) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                item.foodName,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = KcalColors.TextPrimary,
            )
            if (item.portionDescription.isNotBlank()) {
                Text(item.portionDescription, fontSize = 11.sp, color = KcalColors.TextTertiary)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text =
                        stringResource(
                            R.string.nutrition_carbs_short_value,
                            item.macros.carbohydrateG.roundToInt(),
                        ),
                    fontSize = 11.sp,
                    color = KcalColors.MacroCarbs,
                )
                Text(
                    text =
                        stringResource(
                            R.string.nutrition_protein_short_value,
                            item.macros.proteinG.roundToInt(),
                        ),
                    fontSize = 11.sp,
                    color = KcalColors.MacroProtein,
                )
                Text(
                    text =
                        stringResource(
                            R.string.nutrition_fat_short_value,
                            item.macros.fatG.roundToInt(),
                        ),
                    fontSize = 11.sp,
                    color = KcalColors.MacroFat,
                )
            }
        }
        Text(
            "${item.caloriesKcal.roundToInt()} kcal",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = KcalColors.TextPrimary,
        )
    }
}

// ─── 텍스트 검색 영역 ────────────────────────────────────────────────────────
// 두 가지 진입점에서 사용된다:
//  1) 분석 결과가 있는 상태에서 "재검색" 영역 (showHint = true, autoFocus = false)
//  2) "텍스트 검색" 옵션 진입 시 상단 메인 입력 영역 (showHint = false, autoFocus = true)

@Composable
private fun TextSearchSection(
    query: String,
    onQueryChange: (String) -> Unit,
    isLoading: Boolean,
    onSearch: () -> Unit,
    modifier: Modifier = Modifier,
    showHint: Boolean = true,
    autoFocus: Boolean = false,
) {
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(autoFocus) {
        if (autoFocus) {
            focusRequester.requestFocus()
            keyboardController?.show()
        }
    }

    Column(modifier = modifier.fillMaxWidth()) {
        if (showHint) {
            Text(
                text = stringResource(R.string.measure_text_search_hint),
                fontSize = 12.sp,
                color = KcalColors.TextTertiary,
                modifier = Modifier.padding(bottom = 8.dp),
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = {
                    Text(
                        text = stringResource(R.string.measure_input_food_name),
                        fontSize = 13.sp,
                        color = KcalColors.TextTertiary,
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors =
                    OutlinedTextFieldDefaults.colors(
                        focusedTextColor = KcalColors.TextPrimary,
                        unfocusedTextColor = KcalColors.TextPrimary,
                        cursorColor = KcalColors.AccentGreen,
                        focusedBorderColor = KcalColors.AccentGreen,
                        unfocusedBorderColor = KcalColors.Border,
                    ),
                modifier =
                    Modifier
                        .weight(1f)
                        .focusRequester(focusRequester),
            )
            Button(
                onClick = onSearch,
                enabled = query.isNotBlank() && !isLoading,
                shape = RoundedCornerShape(12.dp),
                colors =
                    ButtonDefaults.buttonColors(
                        containerColor = KcalColors.AccentGreen,
                        disabledContainerColor = KcalColors.Track,
                    ),
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        color = Color.White,
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                    )
                } else {
                    Text(
                        stringResource(R.string.measure_search),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

@Composable
private fun NoFoodFoundCard(message: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = KcalColors.WarningBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                stringResource(R.string.measure_no_food_found_title),
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = KcalColors.Warning,
            )
            Spacer(Modifier.height(6.dp))
            Text(message, fontSize = 13.sp, color = KcalColors.Warning, lineHeight = 20.sp)
        }
    }
}

@Composable
private fun AnalysisErrorCard(message: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = KcalColors.ErrorBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                stringResource(R.string.measure_analyze_failed),
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = KcalColors.Error,
            )
            Spacer(Modifier.height(6.dp))
            Text(message, fontSize = 13.sp, color = KcalColors.Error, lineHeight = 20.sp)
        }
    }
}

// ─── Preview ──────────────────────────────────────────────────────────────────

@Preview(showBackground = true, locale = "ko")
@Composable
private fun MeasureContentInitialPreview() {
    KcalSearchTheme {
        MeasureContent(
            uiState = UiState.Initial,
            analyzeResult = null,
            saveState = SaveState.Idle,
            onReset = {},
            onAnalyzeImage = {},
            onSearchText = {},
            onSave = { _, _, _, _, _ -> },
        )
    }
}

@Preview(showBackground = true, heightDp = 1200, locale = "ko")
@Composable
private fun MeasureContentResultPreview() {
    val items =
        listOf(
            DetectedFoodItem(
                foodName = "김치찌개",
                confidence = 0.92f,
                portionDescription = "1인분 (400g)",
                caloriesKcal = 320f,
                macros = Macros(carbohydrateG = 18f, proteinG = 22f, fatG = 16f),
            ),
        )
    KcalSearchTheme {
        MeasureContent(
            uiState = UiState.Success(outputText = ""),
            analyzeResult =
                CalorieResult(
                    requestId = "preview",
                    analyzedAt = "",
                    imageReceived = true,
                    imageSizeBytes = null,
                    message = "",
                    geminiItems = items,
                    claudeItems = items,
                    geminiTotalCaloriesKcal = 320.0,
                    claudeTotalCaloriesKcal = 320.0,
                    disclaimer = "",
                ),
            saveState = SaveState.Idle,
            onReset = {},
            onAnalyzeImage = {},
            onSearchText = {},
            onSave = { _, _, _, _, _ -> },
        )
    }
}

@Preview(showBackground = true, locale = "ko")
@Composable
private fun ReplaceRecordsDialogPreview() {
    KcalSearchTheme {
        ReplaceRecordsDialog(
            mealType = MealType.LUNCH,
            existingCount = 2,
            onConfirm = {},
            onDismiss = {},
        )
    }
}
