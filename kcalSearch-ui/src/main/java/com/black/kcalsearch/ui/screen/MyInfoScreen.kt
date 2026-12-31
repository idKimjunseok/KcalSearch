package com.black.kcalsearch.ui.screen

import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.black.kcalsearch.domain.model.Gender
import com.black.kcalsearch.domain.model.UserProfile
import com.black.kcalsearch.resources.R
import com.black.kcalsearch.ui.model.labelRes
import com.black.kcalsearch.ui.theme.KcalColors
import com.black.kcalsearch.ui.theme.KcalSearchTheme
import com.black.kcalsearch.ui.viewmodel.MyInfoUiState
import com.black.kcalsearch.ui.viewmodel.UserProfileViewModel

// ─── Screen ───────────────────────────────────────────────────────────────────

@Composable
fun MyInfoScreen(
    modifier: Modifier = Modifier,
    onNavigateBack: () -> Unit = {},
    onNavigateToEdit: () -> Unit = {},
    viewModel: UserProfileViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    MyInfoContent(
        uiState = uiState,
        onNavigateBack = onNavigateBack,
        onNavigateToEdit = onNavigateToEdit,
        modifier = modifier,
    )
}

@Composable
private fun MyInfoContent(
    uiState: MyInfoUiState,
    onNavigateBack: () -> Unit,
    onNavigateToEdit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier =
            modifier
                .fillMaxSize()
                .background(KcalColors.BgPage),
    ) {
        MyInfoHeader(
            title = stringResource(R.string.myinfo_title),
            onBack = onNavigateBack,
        )

        if (uiState.isLoading) {
            Box(
                modifier =
                    Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(color = KcalColors.AccentGreen)
            }
        } else {
            MyInfoViewContent(
                profile = uiState.profile,
                onEdit = onNavigateToEdit,
                modifier =
                    Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
            )
        }
    }
}

// ─── 헤더 ─────────────────────────────────────────────────────────────────────

@Composable
internal fun MyInfoHeader(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "‹",
            fontSize = 24.sp,
            color = KcalColors.TextPrimary,
            modifier =
                Modifier
                    .clickable(onClick = onBack)
                    .padding(end = 12.dp),
        )
        Text(
            text = title,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            color = KcalColors.TextPrimary,
        )
    }
}

// ─── 조회 화면 ────────────────────────────────────────────────────────────────

@Composable
private fun MyInfoViewContent(
    profile: UserProfile?,
    onEdit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(horizontal = 16.dp),
    ) {
        Text(
            text = stringResource(R.string.myinfo_edit_intro),
            fontSize = 13.sp,
            color = KcalColors.TextTertiary,
        )
        Spacer(modifier = Modifier.height(20.dp))

        if (profile == null) {
            // 정보 없음 안내
            Spacer(modifier = Modifier.height(40.dp))
            Text(
                text = stringResource(R.string.myinfo_no_info),
                fontSize = 15.sp,
                color = KcalColors.TextTertiary,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.myinfo_no_info_hint),
                fontSize = 13.sp,
                color = KcalColors.TextTertiary,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
            Spacer(modifier = Modifier.height(32.dp))
        } else {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = KcalColors.Surface),
                border = androidx.compose.foundation.BorderStroke(0.5.dp, KcalColors.Border),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            ) {
                Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                    val notSet = stringResource(R.string.common_not_set)
                    InfoRow(label = stringResource(R.string.myinfo_name), value = profile.nickname)
                    HorizontalDivider(color = KcalColors.Divider, thickness = 0.5.dp)
                    InfoRow(
                        label = stringResource(R.string.myinfo_age),
                        value = stringResource(R.string.age_format, profile.age),
                    )
                    HorizontalDivider(color = KcalColors.Divider, thickness = 0.5.dp)
                    InfoRow(
                        label = stringResource(R.string.myinfo_gender),
                        value = stringResource(profile.gender.labelRes()),
                    )
                    HorizontalDivider(color = KcalColors.Divider, thickness = 0.5.dp)
                    InfoRow(
                        label = stringResource(R.string.myinfo_height),
                        value =
                            profile.heightCm?.let { stringResource(R.string.cm_format, it) }
                                ?: notSet,
                        valueMuted = profile.heightCm == null,
                    )
                    HorizontalDivider(color = KcalColors.Divider, thickness = 0.5.dp)
                    InfoRow(
                        label = stringResource(R.string.myinfo_weight),
                        value =
                            profile.weightKg?.let { stringResource(R.string.kg_format, it) }
                                ?: notSet,
                        valueMuted = profile.weightKg == null,
                    )
                    HorizontalDivider(color = KcalColors.Divider, thickness = 0.5.dp)
                    InfoRow(
                        label = stringResource(R.string.myinfo_recommended_kcal),
                        value =
                            profile.dailyCaloriesKcal?.let {
                                stringResource(
                                    R.string.kcal_format,
                                    it,
                                )
                            }
                                ?: stringResource(R.string.myinfo_recommended_kcal_not_calculated),
                        valueMuted = profile.dailyCaloriesKcal == null,
                    )
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }

        Button(
            onClick = onEdit,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = KcalColors.AccentGreen),
        ) {
            Text(
                stringResource(R.string.myinfo_edit_button),
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun InfoRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    valueMuted: Boolean = false,
) {
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            fontSize = 15.sp,
            color = KcalColors.TextPrimary,
            fontWeight = FontWeight.Medium,
        )
        Text(
            text = value,
            fontSize = 15.sp,
            color = if (valueMuted) KcalColors.TextTertiary else KcalColors.TextPrimary,
        )
    }
}

// ─── Preview ──────────────────────────────────────────────────────────────────

@Preview(showBackground = true, locale = "ko")
@Composable
private fun MyInfoContentPreview() {
    KcalSearchTheme {
        MyInfoContent(
            uiState =
                MyInfoUiState(
                    isLoading = false,
                    profile =
                        UserProfile(
                            nickname = "홍길동",
                            age = 30,
                            gender = Gender.MALE,
                            heightCm = 175f,
                            weightKg = 70f,
                            dailyCaloriesKcal = 2200,
                        ),
                ),
            onNavigateBack = {},
            onNavigateToEdit = {},
        )
    }
}

@Preview(showBackground = true, locale = "ko")
@Composable
private fun MyInfoContentEmptyPreview() {
    KcalSearchTheme {
        MyInfoContent(
            uiState = MyInfoUiState(isLoading = false),
            onNavigateBack = {},
            onNavigateToEdit = {},
        )
    }
}
