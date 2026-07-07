package com.black.kcalsearch.ui.screen

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.black.camera.isCameraPermissionGranted
import com.black.kcalsearch.resources.R
import com.black.kcalsearch.ui.theme.KcalColors
import com.black.kcalsearch.ui.util.OnResume
import com.black.kcalsearch.ui.viewmodel.DayStatus
import com.black.kcalsearch.ui.viewmodel.DietItem
import com.black.kcalsearch.ui.viewmodel.HomeUiState
import com.black.kcalsearch.ui.viewmodel.HomeViewModel
import com.black.kcalsearch.ui.viewmodel.MacroKind
import com.black.kcalsearch.ui.viewmodel.MacroNutrient
import com.black.kcalsearch.ui.viewmodel.OnboardingViewModel
import com.black.kcalsearch.ui.viewmodel.WeekDay

// ─── Routes ───────────────────────────────────────────────────────────────────

private object Route {
    const val HOME = "Home"
    const val RECORD = "Record"
    const val MEASURE = "Measure"
    const val STATS = "Stats"
    const val MORE = "More"
    const val MY_INFO = "MyInfo"
    const val MY_INFO_EDIT = "MyInfoEdit"
    const val FEEDBACK = "Feedback"

    /** MEASURE 진입 시 선택된 갤러리 이미지 URI를 전달하기 위한 optional query 파라미터. */
    const val ARG_INITIAL_URI = "uri"

    /** MEASURE 진입 시 텍스트 검색 모드로 자동 활성화할지 전달하기 위한 optional query 파라미터. */
    const val ARG_TEXT_MODE = "textMode"
    val MEASURE_WITH_ARGS =
        "$MEASURE?$ARG_INITIAL_URI={$ARG_INITIAL_URI}&$ARG_TEXT_MODE={$ARG_TEXT_MODE}"
}

// UI 모델은 HomeViewModel.kt 로 이동 (HomeUiState, MacroNutrient, DietItem, WeekDay, DayStatus)

// ─── App Navigation Root ──────────────────────────────────────────────────────
@Preview
@Composable
fun KcalApp() {
    val onboardingViewModel: OnboardingViewModel = hiltViewModel()
    val hasSeenOnboarding by onboardingViewModel.hasSeenOnboarding.collectAsStateWithLifecycle()

    if (hasSeenOnboarding == false) {
        OnboardingScreen(onFinished = onboardingViewModel::markOnboardingSeen)
        return
    }
    if (hasSeenOnboarding == null) return

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val context = LocalContext.current

    // 측정 옵션 시트 / 카메라 캡처 뷰 상태 — 두 뷰 모두 BottomNavBar 외부에서 렌더되어야 하므로
    // KcalApp이 상태를 소유하고 BottomNavBar에는 콜백만 전달한다.
    var showMeasureOptions by rememberSaveable { mutableStateOf(false) }
    var showCameraCapture by rememberSaveable { mutableStateOf(false) }
    // 카메라 권한이 없는 상태에서 사진촬영을 시도한 경우, 권한 결과를 기다리는 중인지 표시.
    var awaitingCameraPermission by rememberSaveable { mutableStateOf(false) }

    fun navigateToMeasure(
        uri: Uri? = null,
        textMode: Boolean = false,
    ) {
        val parts =
            buildList {
                uri?.let { add("${Route.ARG_INITIAL_URI}=${Uri.encode(it.toString())}") }
                if (textMode) add("${Route.ARG_TEXT_MODE}=true")
            }
        val route =
            if (parts.isEmpty()) {
                Route.MEASURE
            } else {
                "${Route.MEASURE}?${parts.joinToString("&")}"
            }
        // saveState/restoreState를 사용하지 않음: 새 이미지/텍스트 모드로 진입할 때마다
        // 이전 Measure 화면 상태(및 이전 uri 인자)를 복원하면 새로 선택한 이미지가
        // 화면에 표시되지 않는 문제가 발생한다. 항상 새 인자로 화면을 새로 생성한다.
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id)
            launchSingleTop = true
        }
    }

    val pickMediaForMeasure =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.PickVisualMedia(),
        ) { uri: Uri? ->
            if (uri != null) navigateToMeasure(uri = uri)
        }

    val cameraPermissionLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission(),
        ) { granted ->
            if (granted && awaitingCameraPermission) {
                showCameraCapture = true
            }
            // 거부 시: 시트는 이미 닫혔으므로 별도 동작 없음 (사용자에게 자연스러운 취소 흐름)
            awaitingCameraPermission = false
        }

    Scaffold(
        containerColor = KcalColors.BgPage,
        bottomBar = {
            BottomNavBar(
                navController = navController,
                currentRoute = currentRoute,
                onMeasureTap = { showMeasureOptions = true },
                // 카메라 캡처 중 어떤 탭이든 누르면 카메라부터 닫는다.
                onAnyTabTap = { showCameraCapture = false },
            )
        },
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding).consumeWindowInsets(innerPadding)) {
            NavHost(
                navController = navController,
                startDestination = Route.HOME,
            ) {
                composable(Route.HOME) {
                    HomeScreen(
                        onNavigateToMeasure = { showMeasureOptions = true },
                    )
                }
                composable(Route.RECORD) {
                    RecordScreen(
                        onNavigateToMeasure = { showMeasureOptions = true },
                    )
                }
                composable(
                    route = Route.MEASURE_WITH_ARGS,
                    arguments =
                        listOf(
                            navArgument(Route.ARG_INITIAL_URI) {
                                type = NavType.StringType
                                nullable = true
                                defaultValue = null
                            },
                            navArgument(Route.ARG_TEXT_MODE) {
                                type = NavType.BoolType
                                defaultValue = false
                            },
                        ),
                ) { backStackEntry ->
                    // NavType.StringType은 쿼리 파라미터를 자동 URL-decode하므로 추가 Uri.decode 불필요.
                    val uriString = backStackEntry.arguments?.getString(Route.ARG_INITIAL_URI)
                    val initialUri = uriString?.let { runCatching { it.toUri() }.getOrNull() }
                    val initialTextMode =
                        backStackEntry.arguments?.getBoolean(Route.ARG_TEXT_MODE) == true
                    MeasureScreen(initialUri = initialUri, initialTextMode = initialTextMode)
                }
                composable(Route.STATS) { StatsScreen() }
                composable(Route.MORE) {
                    MoreScreen(
                        onNavigateToMyInfo = { navController.navigate(Route.MY_INFO) },
                        onNavigateToFeedback = { navController.navigate(Route.FEEDBACK) },
                    )
                }
                composable(Route.MY_INFO) {
                    MyInfoScreen(
                        onNavigateBack = { navController.popBackStack() },
                        onNavigateToEdit = { navController.navigate(Route.MY_INFO_EDIT) },
                    )
                }
                composable(Route.MY_INFO_EDIT) {
                    MyInfoEditScreen(onNavigateBack = { navController.popBackStack() })
                }
                composable(Route.FEEDBACK) {
                    FeedbackScreen(onNavigateBack = { navController.popBackStack() })
                }
            }

            // ── 카메라 캡처 오버레이 ─────────────────────────────────────────
            // Scaffold content 슬롯 안에 fillMaxSize로 렌더되므로 BottomNavBar는 가리지 않음.
            if (showCameraCapture) {
                CameraCaptureView(
                    onCaptured = { uri ->
                        showCameraCapture = false
                        navigateToMeasure(uri = uri)
                    },
                    onDismiss = { showCameraCapture = false },
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }

    // ── 측정 옵션 시트 — 사진촬영 / 이미지 불러오기 / 텍스트 검색 ──────────────
    if (showMeasureOptions) {
        MeasureOptionsSheet(
            onDismiss = { showMeasureOptions = false },
            onTakePhoto = {
                showMeasureOptions = false
                if (context.isCameraPermissionGranted()) {
                    showCameraCapture = true
                } else {
                    awaitingCameraPermission = true
                    cameraPermissionLauncher.launch(android.Manifest.permission.CAMERA)
                }
            },
            onPickFromGallery = {
                showMeasureOptions = false
                pickMediaForMeasure.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                )
            },
            onSearchText = {
                showMeasureOptions = false
                navigateToMeasure(textMode = true)
            },
        )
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

// 좌측 2탭: 홈, 기록 — 재구성마다 새 리스트가 생성되지 않도록 top-level로 고정.
private val leftNavTabs =
    listOf(
        Triple(R.string.tab_home, Route.HOME, R.drawable.ic_nav_home),
        Triple(R.string.tab_record, Route.RECORD, R.drawable.ic_nav_record),
    )

// 우측 2탭: 통계, 더보기 — 재구성마다 새 리스트가 생성되지 않도록 top-level로 고정.
private val rightNavTabs =
    listOf(
        Triple(R.string.tab_stats, Route.STATS, R.drawable.ic_nav_stats),
        Triple(R.string.tab_more, Route.MORE, R.drawable.ic_nav_more),
    )

@Composable
fun BottomNavBar(
    navController: NavController,
    currentRoute: String?,
    onMeasureTap: () -> Unit,
    onAnyTabTap: () -> Unit = {},
) {
    val activeColor = colorResource(R.color.nav_icon_active)
    val inactiveColor = colorResource(R.color.nav_icon)
    // Route.MEASURE의 실제 route 템플릿은 "Measure?uri={uri}"이므로 prefix로 비교.
    val isMeasure = currentRoute?.startsWith(Route.MEASURE) == true

    // popUpTo 대상이 그래프의 startDestination(Home)과 같을 때 saveState/restoreState를
    // 함께 쓰면 이전에 저장된 백스택(예: Measure)이 Home 위에 잘못 복원되는 문제가 있어
    // 사용하지 않는다. 항상 start destination까지 pop한 뒤 단순 이동한다.
    fun navigateTo(route: String) {
        onAnyTabTap()
        if (route == Route.HOME) {
            // Home은 항상 start destination이므로 popUpTo 후 navigate("Home")은
            // 이미 top인 목적지로의 launchSingleTop 재진입(no-op)이 되어, 해당
            // NavBackStackEntry의 Lifecycle이 RESUMED로 복귀하지 못하고 CREATED에
            // 머무는 문제가 있다 (collectAsStateWithLifecycle이 갱신을 멈춤).
            // popBackStack만으로 동일하게 start destination까지 되돌릴 수 있다.
            navController.popBackStack(navController.graph.findStartDestination().id, false)
            return
        }
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id)
            launchSingleTop = true
        }
    }

    // 측정 탭/FAB도 동일하게 onAnyTabTap 측 부수 효과(예: 열려있는 카메라 닫기)를 먼저 트리거한 뒤
    // 옵션 시트를 연다.
    val handleMeasureTap = {
        onAnyTabTap()
        onMeasureTap()
    }

    Box {
        // ── 5탭 NavigationBar ──────────────────────────────────────────────────
        NavigationBar(
            containerColor = KcalColors.Surface,
            tonalElevation = 0.dp,
        ) {
            // 왼쪽 2탭: 홈, 기록
            leftNavTabs.forEach { (labelRes, route, iconRes) ->
                val label = stringResource(labelRes)
                NavigationBarItem(
                    selected = currentRoute == route,
                    onClick = { navigateTo(route) },
                    icon = { Icon(painterResource(iconRes), contentDescription = label) },
                    label = { Text(label, fontSize = 11.sp) },
                    colors =
                        NavigationBarItemDefaults.colors(
                            selectedIconColor = activeColor,
                            selectedTextColor = activeColor,
                            unselectedIconColor = inactiveColor,
                            unselectedTextColor = inactiveColor,
                            indicatorColor = Color.Transparent,
                        ),
                )
            }

            // 중앙 측정탭: 아이콘 슬롯을 다른 탭과 동일한 크기(24dp)로 유지 → 레이블 정렬
            // 실제 카메라 아이콘은 FAB overlay가 담당
            NavigationBarItem(
                selected = isMeasure,
                onClick = handleMeasureTap,
                icon = { Spacer(modifier = Modifier.size(24.dp)) },
                label = { Text(stringResource(R.string.tab_measure), fontSize = 11.sp) },
                colors =
                    NavigationBarItemDefaults.colors(
                        selectedTextColor = activeColor,
                        unselectedTextColor = inactiveColor,
                        indicatorColor = Color.Transparent,
                    ),
            )

            // 오른쪽 2탭: 통계, 더보기
            rightNavTabs.forEach { (labelRes, route, iconRes) ->
                val label = stringResource(labelRes)
                NavigationBarItem(
                    selected = currentRoute == route,
                    onClick = { navigateTo(route) },
                    icon = { Icon(painterResource(iconRes), contentDescription = label) },
                    label = { Text(label, fontSize = 11.sp) },
                    colors =
                        NavigationBarItemDefaults.colors(
                            selectedIconColor = activeColor,
                            selectedTextColor = activeColor,
                            unselectedIconColor = inactiveColor,
                            unselectedTextColor = inactiveColor,
                            indicatorColor = Color.Transparent,
                        ),
                )
            }
        }

        // ── 카메라 FAB — NavigationBar 위에 독립 overlay ──────────────────────
        // align(TopCenter) + offset(y = -16.dp): FAB 상단이 nav bar 위로 16dp 돌출
        // (FAB 56dp 기준: 16dp 위 / 40dp 아래 → 이미지와 유사한 비율)
        Box(
            modifier =
                Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = (-16).dp)
                    .size(56.dp)
                    .shadow(elevation = 6.dp, shape = CircleShape)
                    .clip(CircleShape)
                    .background(activeColor)
                    .clickable(onClick = handleMeasureTap),
            contentAlignment = Alignment.Center,
        ) {
            // ic_nav_measure는 자체 색상(흰 카메라 + 초록 렌즈) 보유 → tint 미적용
            Image(
                painter = painterResource(R.drawable.ic_nav_measure),
                contentDescription = stringResource(R.string.tab_measure),
                modifier = Modifier.size(28.dp),
            )
        }
    }
}

// ─── Screens ──────────────────────────────────────────────────────────────────

@Composable
fun HomeScreen(
    viewModel: HomeViewModel = hiltViewModel(),
    onNavigateToMeasure: () -> Unit = {},
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    OnResume { viewModel.refreshToday() }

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
            onDaySelected = { viewModel.selectDate(it) },
            onAddClick = onNavigateToMeasure,
        )

        Spacer(Modifier.height(28.dp))
    }
}

// RecordScreen → RecordScreen.kt 로 분리

// MeasureScreen → MeasureScreen.kt 로 분리 (BakingViewModel 연동 포함)

// StatsScreen → StatsScreen.kt 로 분리

// MoreScreen → MoreScreen.kt 로 분리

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
    onDaySelected: (java.time.LocalDate) -> Unit,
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
    trackColor: Color = KcalColors.Track,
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
        colors = CardDefaults.cardColors(containerColor = KcalColors.Surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        content()
    }
}
