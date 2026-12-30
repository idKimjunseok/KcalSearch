package com.black.kcalsearch.ui.screen

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.black.kcalsearch.resources.R
import com.black.kcalsearch.ui.theme.KcalColors
import com.black.kcalsearch.ui.theme.KcalSearchTheme

// ─── Screen ───────────────────────────────────────────────────────────────────

@Composable
fun MoreScreen(
    modifier: Modifier = Modifier,
    onNavigateToMyInfo: () -> Unit = {},
    onNavigateToFeedback: () -> Unit = {},
) {
    val context = LocalContext.current
    val versionName = remember { context.resolveVersionName() }

    Column(
        modifier =
            modifier
                .fillMaxSize()
                .background(KcalColors.BgPage)
                .padding(horizontal = 16.dp, vertical = 20.dp),
    ) {
        Text(
            text = stringResource(R.string.tab_more),
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = KcalColors.TextPrimary,
        )

        Spacer(modifier = Modifier.height(20.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = KcalColors.Surface),
            border = androidx.compose.foundation.BorderStroke(0.5.dp, KcalColors.Border),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        ) {
            Column {
                MoreMenuItem(
                    title = stringResource(R.string.myinfo_title),
                    onClick = onNavigateToMyInfo,
                )
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    color = KcalColors.Border,
                    thickness = 0.5.dp,
                )
                MoreMenuItem(
                    title = stringResource(R.string.more_feedback),
                    onClick = onNavigateToFeedback,
                )
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    color = KcalColors.Border,
                    thickness = 0.5.dp,
                )
                MoreVersionItem(versionName = versionName)
            }
        }
    }
}

// ─── 클릭 가능한 메뉴 항목 ────────────────────────────────────────────────────

@Composable
private fun MoreMenuItem(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            color = KcalColors.TextPrimary,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = "›",
            fontSize = 20.sp,
            color = KcalColors.Chevron,
        )
    }
}

// ─── 버전 정보 항목 (클릭 없음) ───────────────────────────────────────────────

@Composable
private fun MoreVersionItem(
    versionName: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.more_version),
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            color = KcalColors.TextPrimary,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = versionName,
            fontSize = 14.sp,
            color = KcalColors.TextTertiary,
        )
    }
}

// ─── 버전 이름 조회 ───────────────────────────────────────────────────────────

private fun Context.resolveVersionName(): String =
    runCatching {
        packageManager.getPackageInfo(packageName, 0).versionName ?: "1.0.0"
    }.getOrDefault("1.0.0")

// ─── Preview ──────────────────────────────────────────────────────────────────

@Preview(showBackground = true, locale = "ko")
@Composable
private fun MoreScreenPreview() {
    KcalSearchTheme {
        MoreScreen()
    }
}
