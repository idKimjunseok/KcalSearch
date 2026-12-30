package com.black.kcalsearch.ui.screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.rememberNavController
import com.black.kcalsearch.resources.R
import com.black.kcalsearch.ui.theme.KcalColors
import com.black.kcalsearch.ui.theme.KcalSearchTheme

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

// ─── Preview ──────────────────────────────────────────────────────────────────

@Preview(showBackground = true, locale = "ko")
@Composable
private fun BottomNavBarPreview() {
    KcalSearchTheme {
        Box(modifier = Modifier.padding(top = 24.dp)) {
            BottomNavBar(
                navController = rememberNavController(),
                currentRoute = Route.HOME,
                onMeasureTap = {},
            )
        }
    }
}
