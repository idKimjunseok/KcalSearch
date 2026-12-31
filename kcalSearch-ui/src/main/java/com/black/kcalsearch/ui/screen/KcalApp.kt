package com.black.kcalsearch.ui.screen

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.content.ContextCompat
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
import com.black.kcalsearch.domain.model.MealType
import com.black.kcalsearch.ui.theme.KcalColors
import com.black.kcalsearch.ui.theme.KcalSearchTheme
import com.black.kcalsearch.ui.viewmodel.OnboardingViewModel

// ─── Routes ───────────────────────────────────────────────────────────────────

internal object Route {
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

    /** 기록 탭의 끼니에서 MEASURE로 진입한 경우, 그 끼니([MealType] 이름)를 전달한다. */
    const val ARG_MEAL = "meal"
    val MEASURE_WITH_ARGS =
        "$MEASURE?$ARG_INITIAL_URI={$ARG_INITIAL_URI}&$ARG_TEXT_MODE={$ARG_TEXT_MODE}" +
            "&$ARG_MEAL={$ARG_MEAL}"
}

// ─── App Navigation Root ──────────────────────────────────────────────────────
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

    // 오후 2시 식사 기록 리마인더 등 푸시 알림을 받으려면 Android 13+에서 런타임 권한이 필요하다.
    // 홈 화면 최초 진입 시 한 번만 요청한다 (거부해도 다시 묻지 않음 — 시스템 정책에 위임).
    val notificationPermissionLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission(),
        ) {}
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    // 측정 옵션 시트 / 카메라 캡처 뷰 상태 — 두 뷰 모두 BottomNavBar 외부에서 렌더되어야 하므로
    // KcalApp이 상태를 소유하고 BottomNavBar에는 콜백만 전달한다.
    var showMeasureOptions by rememberSaveable { mutableStateOf(false) }
    // 기록 탭의 끼니에서 측정을 시작한 경우 그 끼니. 다른 곳에서 시작하면 null.
    var measureMeal by rememberSaveable { mutableStateOf<MealType?>(null) }
    var showCameraCapture by rememberSaveable { mutableStateOf(false) }
    // 카메라 권한이 없는 상태에서 사진촬영을 시도한 경우, 권한 결과를 기다리는 중인지 표시.
    var awaitingCameraPermission by rememberSaveable { mutableStateOf(false) }

    fun openMeasureOptions(meal: MealType? = null) {
        measureMeal = meal
        showMeasureOptions = true
    }

    fun navigateToMeasure(
        uri: Uri? = null,
        textMode: Boolean = false,
    ) {
        val parts =
            buildList {
                uri?.let { add("${Route.ARG_INITIAL_URI}=${Uri.encode(it.toString())}") }
                if (textMode) add("${Route.ARG_TEXT_MODE}=true")
                measureMeal?.let { add("${Route.ARG_MEAL}=${it.name}") }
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

    KcalAppScaffold(
        navController = navController,
        currentRoute = currentRoute,
        onMeasureTap = { openMeasureOptions() },
        // 카메라 캡처 중 어떤 탭이든 누르면 카메라부터 닫는다.
        onAnyTabTap = { showCameraCapture = false },
    ) {
        NavHost(
            navController = navController,
            startDestination = Route.HOME,
        ) {
            composable(Route.HOME) {
                HomeScreen(
                    onNavigateToMeasure = { openMeasureOptions() },
                )
            }
            composable(Route.RECORD) {
                RecordScreen(
                    onNavigateToMeasure = { meal -> openMeasureOptions(meal) },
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
                        navArgument(Route.ARG_MEAL) {
                            type = NavType.StringType
                            nullable = true
                            defaultValue = null
                        },
                    ),
            ) { backStackEntry ->
                // NavType.StringType은 쿼리 파라미터를 자동 URL-decode하므로 추가 Uri.decode 불필요.
                val uriString = backStackEntry.arguments?.getString(Route.ARG_INITIAL_URI)
                val initialUri = uriString?.let { runCatching { it.toUri() }.getOrNull() }
                val initialTextMode =
                    backStackEntry.arguments?.getBoolean(Route.ARG_TEXT_MODE) == true
                val mealName = backStackEntry.arguments?.getString(Route.ARG_MEAL)
                MeasureScreen(
                    initialUri = initialUri,
                    initialTextMode = initialTextMode,
                    initialMeal = MealType.entries.find { it.name == mealName },
                )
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
                    cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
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

@Composable
private fun KcalAppScaffold(
    navController: NavController,
    currentRoute: String?,
    onMeasureTap: () -> Unit,
    onAnyTabTap: () -> Unit,
    content: @Composable () -> Unit,
) {
    Scaffold(
        containerColor = KcalColors.BgPage,
        bottomBar = {
            BottomNavBar(
                navController = navController,
                currentRoute = currentRoute,
                onMeasureTap = onMeasureTap,
                onAnyTabTap = onAnyTabTap,
            )
        },
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding).consumeWindowInsets(innerPadding)) {
            content()
        }
    }
}

// ─── Preview ──────────────────────────────────────────────────────────────────

@Preview(showBackground = true, heightDp = 960, locale = "ko")
@Composable
private fun KcalAppScaffoldPreview() {
    KcalSearchTheme {
        KcalAppScaffold(
            navController = rememberNavController(),
            currentRoute = Route.HOME,
            onMeasureTap = {},
            onAnyTabTap = {},
        ) {
            HomeContent(
                uiState = previewHomeUiState,
                onDaySelected = {},
                onNavigateToMeasure = {},
            )
        }
    }
}
