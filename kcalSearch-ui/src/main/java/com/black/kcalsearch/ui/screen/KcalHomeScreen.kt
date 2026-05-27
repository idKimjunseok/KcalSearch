package com.black.kcalsearch.ui.screen

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.ui.draw.shadow
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.black.camera.isCameraPermissionGranted
import com.black.kcalsearch.ui.R
import com.black.kcalsearch.ui.camera.CameraView
import coil.compose.AsyncImage

// ─── Design Tokens ────────────────────────────────────────────────────────────

private val BgGray        = Color(0xFFF5F5F5)
private val CardWhite     = Color.White
private val PrimaryBlue   = Color(0xFF4A90D9)
private val MacroOrange   = Color(0xFFF5A623)
private val MacroRed      = Color(0xFFE05858)
private val AccentGreen   = Color(0xFF2BAE7E)
private val GreenLight    = Color(0xFFE8F8F1)
private val TextPrimary   = Color(0xFF1A1A1A)
private val TextSecondary = Color(0xFF9E9E9E)
private val TrackGray     = Color(0xFFEEEEEE)
private val SurfaceGray   = Color(0xFFF0F0F0)

// ─── Routes ───────────────────────────────────────────────────────────────────

private object Route {
    const val HOME    = "Home"
    const val RECORD  = "Record"
    const val MEASURE = "Measure"
    const val STATS   = "Stats"
    const val MORE    = "More"
}

// ─── Domain Models ────────────────────────────────────────────────────────────

data class MacroNutrient(
    val name: String,
    val current: Float,
    val goal: Float,
    val color: Color,
)

data class DietItem(
    val emoji: String,
    val mealTime: String,
    val name: String,
    val kcal: Int?,
    val isAddSlot: Boolean = false,
)

enum class DayStatus { DONE, TODAY, FUTURE }

data class WeekDay(val label: String, val status: DayStatus)

// ─── UI State ─────────────────────────────────────────────────────────────────

data class HomeUiState(
    val todayKcal: Int = 1240,
    val goalKcal: Int = 2000,
    val macros: List<MacroNutrient> = listOf(
        MacroNutrient("단백질",  82f,  117f, PrimaryBlue),
        MacroNutrient("탄수화물", 120f, 368f, MacroOrange),
        MacroNutrient("지방",    38f,   91f, MacroRed),
    ),
    val weekDays: List<WeekDay> = listOf(
        WeekDay("월", DayStatus.DONE),
        WeekDay("화", DayStatus.DONE),
        WeekDay("수", DayStatus.DONE),
        WeekDay("목", DayStatus.TODAY),
        WeekDay("금", DayStatus.FUTURE),
        WeekDay("토", DayStatus.FUTURE),
        WeekDay("일", DayStatus.FUTURE),
    ),
    val dietItems: List<DietItem> = listOf(
        DietItem("🌅", "아침", "계란 2개, 토스트",   430),
        DietItem("☀️", "점심", "닭가슴살 샐러드",   546),
        DietItem("🍌", "간식", "바나나 1개",          89),
        DietItem("🌙", "저녁", "아직 기록 없음",    null, isAddSlot = true),
    ),
)

// ─── App Navigation Root ──────────────────────────────────────────────────────
@Preview
@Composable
fun KcalApp() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    Scaffold(
        containerColor = BgGray,
        bottomBar = {
            BottomNavBar(navController = navController, currentRoute = currentRoute)
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Route.HOME,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable(Route.HOME)    { HomeScreen(navController) }
            composable(Route.RECORD)  { RecordScreen() }
            composable(Route.MEASURE) { MeasureScreen() }
            composable(Route.STATS)   { StatsScreen() }
            composable(Route.MORE)    { MoreScreen() }
        }
    }
}

// ─── Bottom Nav Bar ───────────────────────────────────────────────────────────
//
// 구조: NavigationBar(5탭) + 카메라 FAB(독립 overlay)
//
//              ┌─────────────┐
//              │ [카메라 FAB] │  ← nav bar top 위 28dp 돌출
//  ────────────┼─────────────┼──────────────── nav bar top
//  홈  기록  [측정 label]  통계  더보기
//  ────────────┴─────────────┴──────────────── nav bar bottom
//
// • 측정 NavigationBarItem: 아이콘 슬롯은 FAB 크기(56dp)만큼 빈 공간 → 카메라 FAB가 그 위를 채움
// • 카메라 FAB: Box overlay, offset(y = -28dp)으로 nav bar 상단에 절반 돌출
// • Scaffold content padding = NavigationBar 높이만 → 회색 여백 없음

@Composable
fun BottomNavBar(navController: NavController, currentRoute: String?) {
    val activeColor   = colorResource(R.color.nav_icon_active)
    val inactiveColor = colorResource(R.color.nav_icon)
    val isMeasure     = currentRoute == Route.MEASURE

    fun navigateTo(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState    = true
        }
    }

    Box {
        // ── 5탭 NavigationBar ──────────────────────────────────────────────────
        NavigationBar(
            containerColor = CardWhite,
            tonalElevation = 0.dp,
        ) {
            // 왼쪽 2탭: 홈, 기록
            listOf(
                Triple("홈",   Route.HOME,   R.drawable.ic_nav_home),
                Triple("기록", Route.RECORD, R.drawable.ic_nav_record),
            ).forEach { (label, route, iconRes) ->
                NavigationBarItem(
                    selected = currentRoute == route,
                    onClick  = { navigateTo(route) },
                    icon     = { Icon(painterResource(iconRes), contentDescription = label) },
                    label    = { Text(label, fontSize = 11.sp) },
                    colors   = NavigationBarItemDefaults.colors(
                        selectedIconColor   = activeColor,
                        selectedTextColor   = activeColor,
                        unselectedIconColor = inactiveColor,
                        unselectedTextColor = inactiveColor,
                        indicatorColor      = Color.Transparent,
                    ),
                )
            }

            // 중앙 측정탭: 아이콘 슬롯을 다른 탭과 동일한 크기(24dp)로 유지 → 레이블 정렬
            // 실제 카메라 아이콘은 FAB overlay가 담당
            NavigationBarItem(
                selected = isMeasure,
                onClick  = { navigateTo(Route.MEASURE) },
                icon     = { Spacer(modifier = Modifier.size(24.dp)) },
                label    = { Text("측정", fontSize = 11.sp) },
                colors   = NavigationBarItemDefaults.colors(
                    selectedTextColor   = activeColor,
                    unselectedTextColor = inactiveColor,
                    indicatorColor      = Color.Transparent,
                ),
            )

            // 오른쪽 2탭: 통계, 더보기
            listOf(
                Triple("통계",   Route.STATS, R.drawable.ic_nav_stats),
                Triple("더보기", Route.MORE,  R.drawable.ic_nav_more),
            ).forEach { (label, route, iconRes) ->
                NavigationBarItem(
                    selected = currentRoute == route,
                    onClick  = { navigateTo(route) },
                    icon     = { Icon(painterResource(iconRes), contentDescription = label) },
                    label    = { Text(label, fontSize = 11.sp) },
                    colors   = NavigationBarItemDefaults.colors(
                        selectedIconColor   = activeColor,
                        selectedTextColor   = activeColor,
                        unselectedIconColor = inactiveColor,
                        unselectedTextColor = inactiveColor,
                        indicatorColor      = Color.Transparent,
                    ),
                )
            }
        }

        // ── 카메라 FAB — NavigationBar 위에 독립 overlay ──────────────────────
        // align(TopCenter) + offset(y = -16.dp): FAB 상단이 nav bar 위로 16dp 돌출
        // (FAB 56dp 기준: 16dp 위 / 40dp 아래 → 이미지와 유사한 비율)
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = (-16).dp)
                .size(56.dp)
                .shadow(elevation = 6.dp, shape = CircleShape)
                .clip(CircleShape)
                .background(activeColor)
                .clickable { navigateTo(Route.MEASURE) },
            contentAlignment = Alignment.Center,
        ) {
            // ic_nav_measure는 자체 색상(흰 카메라 + 초록 렌즈) 보유 → tint 미적용
            Image(
                painter            = painterResource(R.drawable.ic_nav_measure),
                contentDescription = "측정",
                modifier           = Modifier.size(28.dp),
            )
        }
    }
}

// ─── Screens ──────────────────────────────────────────────────────────────────

@Composable
fun HomeScreen(navController: NavController) {
    val uiState by remember { mutableStateOf(HomeUiState()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgGray)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
    ) {
        Spacer(Modifier.height(20.dp))

        Text(
            text = "오늘 · 5월 22일 목요일",
            color = TextSecondary,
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
            onAddClick = { navController.navigate(Route.RECORD) },
        )

        Spacer(Modifier.height(28.dp))
    }
}

@Composable
fun RecordScreen() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("기록 화면", fontSize = 20.sp, color = TextSecondary)
    }
}

@Composable
fun MeasureScreen() {
    var capturedImageUri by remember { mutableStateOf<Uri?>(null) }
    var showCamera by remember { mutableStateOf(false) }
    val context = LocalContext.current

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri -> capturedImageUri = uri }
    )

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted ->
            if (isGranted) {
                showCamera = true
            }
        }
    )

    if (showCamera) {
        CameraView(onImageCaptured = { uri ->
            capturedImageUri = uri
            showCamera = false
        })
        return
    }

    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        if (capturedImageUri != null) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                AsyncImage(
                    model = capturedImageUri,
                    contentDescription = "선택된 이미지",
                    modifier = Modifier
                        .size(300.dp)
                        .clip(RoundedCornerShape(16.dp))
                )
                Spacer(Modifier.height(24.dp))
                Button(
                    onClick = { /* 분석 로직 실행 */ },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentGreen)
                ) {
                    Text("이미지 분석하기", color = Color.White)
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    "다시 선택하기",
                    color = TextSecondary,
                    modifier = Modifier.clickable { capturedImageUri = null }
                )
            }
        } else {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    painter = painterResource(R.drawable.ic_nav_measure),
                    contentDescription = null,
                    modifier = Modifier.size(64.dp),
                    tint = TextSecondary
                )
                Spacer(Modifier.height(16.dp))
                Text("식단을 분석할 방법을 선택하세요", color = TextPrimary, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(32.dp))

                Button(
                    onClick = {
                        if (context.isCameraPermissionGranted()) {
                            showCamera = true
                        } else {
                            permissionLauncher.launch(android.Manifest.permission.CAMERA)
                        }
                    },
                    modifier = Modifier.fillMaxWidth(0.7f),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                ) {
                    Text("카메라로 촬영")
                }

                Spacer(Modifier.height(12.dp))

                Button(
                    onClick = {
                        galleryLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    modifier = Modifier.fillMaxWidth(0.7f),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                ) {
                    Text("갤러리에서 선택", color = TextPrimary)
                }
            }
        }
    }
}

@Composable
fun StatsScreen() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("통계 화면", fontSize = 20.sp, color = TextSecondary)
    }
}

@Composable
fun MoreScreen() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("더보기 화면", fontSize = 20.sp, color = TextSecondary)
    }
}

// ─── Home: CalorieSummaryCard ─────────────────────────────────────────────────

@Composable
fun CalorieSummaryCard(uiState: HomeUiState) {
    val progress = uiState.todayKcal.toFloat() / uiState.goalKcal.toFloat()
    val remaining = uiState.goalKcal - uiState.todayKcal

    HomeCard {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            DonutChart(
                progress = progress,
                trackColor = TrackGray,
                progressColor = PrimaryBlue,
                size = 104.dp,
                strokeWidth = 12.dp,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "%,d".format(uiState.todayKcal),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                    )
                    Text("kcal", fontSize = 11.sp, color = TextSecondary)
                }
            }

            Spacer(Modifier.width(20.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text("오늘 섭취", color = TextSecondary, fontSize = 13.sp)
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = "%,d".format(uiState.todayKcal),
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                    )
                    Text(
                        text = " / %,d kcal".format(uiState.goalKcal),
                        fontSize = 14.sp,
                        color = TextSecondary,
                        modifier = Modifier.padding(bottom = 5.dp),
                    )
                }
                Spacer(Modifier.height(10.dp))
                NutrientProgressBar(
                    progress = progress,
                    color = PrimaryBlue,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "%,d kcal 남음".format(remaining),
                    color = TextSecondary,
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
                "영양소 섭취",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary,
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
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(macro.color),
        )
        Spacer(Modifier.width(8.dp))
        Text(
            macro.name,
            fontSize = 14.sp,
            color = TextPrimary,
            modifier = Modifier.width(52.dp),
        )
        Spacer(Modifier.width(8.dp))
        NutrientProgressBar(
            progress = progress,
            color = macro.color,
            modifier = Modifier.weight(1f),
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = buildString {
                append("${macro.current.toInt()} /\n${macro.goal.toInt()}g")
            },
            fontSize = 12.sp,
            color = TextSecondary,
            textAlign = TextAlign.End,
            lineHeight = 16.sp,
            modifier = Modifier.width(52.dp),
        )
    }
}

// ─── Home: WeeklyDietCard ─────────────────────────────────────────────────────

@Composable
fun WeeklyDietCard(uiState: HomeUiState, onAddClick: () -> Unit) {
    HomeCard {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                "이번 주 식단",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary,
            )
            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                uiState.weekDays.forEach { WeekDayChip(it) }
            }

            Spacer(Modifier.height(16.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(TrackGray),
            )

            uiState.dietItems.forEach { item ->
                DietListItem(item = item, onAddClick = onAddClick)
            }
        }
    }
}

@Composable
private fun WeekDayChip(weekDay: WeekDay) {
    val iconRes = when (weekDay.status) {
        DayStatus.TODAY  -> R.drawable.ic_check_today
        DayStatus.DONE   -> R.drawable.ic_check_done
        DayStatus.FUTURE -> R.drawable.ic_check_empty
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            weekDay.label,
            fontSize = 12.sp,
            color = TextSecondary,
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
fun DietListItem(item: DietItem, onAddClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(50.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(BgGray),
            contentAlignment = Alignment.Center,
        ) {
            Text(item.emoji, fontSize = 24.sp)
        }

        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(item.mealTime, fontSize = 11.sp, color = TextSecondary)
            Spacer(Modifier.height(2.dp))
            Text(
                text = item.name,
                fontSize = 14.sp,
                fontWeight = if (item.isAddSlot) FontWeight.Normal else FontWeight.Medium,
                color = if (item.isAddSlot) TextSecondary else TextPrimary,
            )
        }

        if (item.isAddSlot) {
            Text(
                text = "+ 추가",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = AccentGreen,
                modifier = Modifier.clickable { onAddClick() },
            )
        } else {
            item.kcal?.let {
                Text(
                    text = "%,d kcal".format(it),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextPrimary,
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
    var target by remember { mutableFloatStateOf(0f) }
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
    trackColor: Color = TrackGray,
    barHeight: Dp = 7.dp,
) {
    var target by remember { mutableFloatStateOf(0f) }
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
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        content()
    }
}
