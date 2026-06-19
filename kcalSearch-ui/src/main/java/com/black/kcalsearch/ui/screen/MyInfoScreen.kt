package com.black.kcalsearch.ui.screen

import androidx.compose.animation.core.snap
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.BringIntoViewSpec
import androidx.compose.foundation.gestures.LocalBringIntoViewSpec
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.black.kcalsearch.domain.model.Gender
import com.black.kcalsearch.ui.model.labelRes
import com.black.kcalsearch.domain.model.UserProfile
import com.black.kcalsearch.resources.R
import com.black.kcalsearch.ui.theme.KcalColors
import com.black.kcalsearch.ui.viewmodel.UserProfileViewModel

// ─── Screen ───────────────────────────────────────────────────────────────────

@Composable
fun MyInfoScreen(
    modifier: Modifier = Modifier,
    onNavigateBack: () -> Unit = {},
    viewModel: UserProfileViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // 편집 모드는 로컬 상태로 관리 (화면을 나가면 초기화)
    var isEditMode by rememberSaveable { mutableStateOf(false) }
    var isSaveRequested by rememberSaveable { mutableStateOf(false) }

    // 저장 완료 시 편집 모드 종료
    LaunchedEffect(uiState.isSaving, uiState.saveError, isSaveRequested) {
        if (isSaveRequested && !uiState.isSaving) {
            if (uiState.saveError == null) {
                isEditMode = false
            }
            isSaveRequested = false
        }
    }

    Column(
        modifier =
            modifier
                .fillMaxSize()
                .background(KcalColors.BgPage)
                .imePadding(),
    ) {
        // ── 헤더 ─────────────────────────────────────────────────────────────
        MyInfoHeader(
            isEditMode = isEditMode,
            onBack = onNavigateBack,
        )

        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = KcalColors.AccentGreen)
                }
            }

            isEditMode -> {
                // 입력 필드 영역만 스크롤되고, 저장/취소 버튼은 키보드 위에 고정 표시.
                MyInfoEditContent(
                    profile = uiState.profile,
                    isSaving = uiState.isSaving,
                    saveError = uiState.saveError,
                    onSave = { nickname, age, gender, heightCm, weightKg ->
                        isSaveRequested = true
                        viewModel.save(nickname, age, gender, heightCm, weightKg)
                    },
                    onCancel = {
                        viewModel.clearSaveError()
                        isSaveRequested = false
                        isEditMode = false
                    },
                    modifier = Modifier.weight(1f),
                )
            }

            else -> {
                MyInfoViewContent(
                    profile = uiState.profile,
                    onEdit = { isEditMode = true },
                    modifier =
                        Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                )
            }
        }
    }
}

// ─── 헤더 ─────────────────────────────────────────────────────────────────────

@Composable
private fun MyInfoHeader(
    isEditMode: Boolean,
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
            text =
                stringResource(
                    if (isEditMode) R.string.myinfo_edit_title else R.string.myinfo_title,
                ),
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
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }

        Button(
            onClick = onEdit,
            modifier = Modifier.fillMaxWidth().height(52.dp),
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

// ─── 편집 화면 ────────────────────────────────────────────────────────────────

// 포커스된 필드를 화면에 보이도록 스크롤할 때 기본 스프링 애니메이션을 사용하면,
// 키보드가 올라오는 애니메이션과 타이밍이 어긋나면서 맨 아래 필드(몸무게) 포커스 시
// 저장/취소 버튼 아래로 BottomNavBar가 한 프레임 노출되는 현상이 발생한다.
// 스크롤을 즉시(애니메이션 없이) 이동시켜 키보드 애니메이션과의 불일치를 없앤다.
@OptIn(ExperimentalFoundationApi::class)
private object InstantBringIntoViewSpec : BringIntoViewSpec {
    override val scrollAnimationSpec = snap<Float>()
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MyInfoEditContent(
    profile: UserProfile?,
    isSaving: Boolean,
    saveError: String?,
    onSave: (String, Int, Gender, Float?, Float?) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // 기존 프로필 값으로 초기화
    var nickname by rememberSaveable { mutableStateOf(profile?.nickname ?: "") }
    var age by rememberSaveable { mutableStateOf(profile?.age?.toString() ?: "") }
    var gender by rememberSaveable { mutableStateOf(profile?.gender) }
    var height by rememberSaveable { mutableStateOf(profile?.heightCm?.toString() ?: "") }
    var weight by rememberSaveable { mutableStateOf(profile?.weightKg?.toString() ?: "") }

    // 유효성 검사
    val isNicknameValid = nickname.isNotBlank()
    val isAgeValid = age.toIntOrNull()?.let { it in 1..120 } ?: false
    val isGenderValid = gender != null
    val canSave = isNicknameValid && isAgeValid && isGenderValid && !isSaving

    Column(modifier = modifier.fillMaxWidth()) {
        // 입력 필드 영역: 남은 공간을 차지하며 자체적으로 스크롤된다.
        CompositionLocalProvider(LocalBringIntoViewSpec provides InstantBringIntoViewSpec) {
            Column(
                modifier =
                    Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp),
            ) {
                // 이름 *
                FormLabel(text = stringResource(R.string.myinfo_name), required = true)
                OutlinedTextField(
                    value = nickname,
                    onValueChange = { nickname = it },
                    placeholder = {
                        Text(
                            stringResource(R.string.myinfo_name_placeholder),
                            color = KcalColors.TextTertiary,
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(16.dp))

                // 나이 *
                FormLabel(text = stringResource(R.string.myinfo_age), required = true)
                OutlinedTextField(
                    value = age,
                    onValueChange = { if (it.length <= 3) age = it.filter { c -> c.isDigit() } },
                    placeholder = {
                        Text(
                            stringResource(R.string.myinfo_age_placeholder),
                            color = KcalColors.TextTertiary,
                        )
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(16.dp))

                // 성별 *
                FormLabel(text = stringResource(R.string.myinfo_gender), required = true)
                GenderSelector(
                    selected = gender,
                    onSelect = { gender = it },
                )
                Spacer(modifier = Modifier.height(16.dp))

                // 키 (선택사항)
                FormLabel(text = stringResource(R.string.myinfo_height), required = false)
                OutlinedTextField(
                    value = height,
                    onValueChange = { height = it.filter { c -> c.isDigit() || c == '.' } },
                    placeholder = {
                        Text(
                            stringResource(R.string.myinfo_height_placeholder),
                            color = KcalColors.TextTertiary,
                        )
                    },
                    suffix = { Text("cm", color = KcalColors.TextTertiary) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(16.dp))

                // 몸무게 (선택사항)
                FormLabel(text = stringResource(R.string.myinfo_weight), required = false)
                OutlinedTextField(
                    value = weight,
                    onValueChange = { weight = it.filter { c -> c.isDigit() || c == '.' } },
                    placeholder = {
                        Text(
                            stringResource(R.string.myinfo_weight_placeholder),
                            color = KcalColors.TextTertiary,
                        )
                    },
                    suffix = { Text("kg", color = KcalColors.TextTertiary) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                )

                // 저장 에러 메시지
                if (saveError != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(text = saveError, fontSize = 13.sp, color = KcalColors.Error)
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }

        // ── 저장/취소 버튼: 스크롤 영역 밖에 고정, 키보드 위에 표시 ──────────────
        // imePadding()은 화면 전체 Column(루트)에 적용되어 있으므로 여기서는 불필요.
        Column(
            modifier =
                Modifier
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 12.dp),
        ) {
            // 저장하기 버튼
            Button(
                onClick = {
                    val safeGender = gender ?: return@Button
                    onSave(
                        nickname.trim(),
                        age.toIntOrNull() ?: 0,
                        safeGender,
                        height.toFloatOrNull(),
                        weight.toFloatOrNull(),
                    )
                },
                enabled = canSave,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors =
                    ButtonDefaults.buttonColors(
                        containerColor = KcalColors.AccentGreen,
                        disabledContainerColor = KcalColors.Track,
                    ),
            ) {
                if (isSaving) {
                    CircularProgressIndicator(
                        color = Color.White,
                        modifier = Modifier.width(22.dp).height(22.dp),
                        strokeWidth = 2.5.dp,
                    )
                } else {
                    Text(
                        stringResource(R.string.common_save),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 취소 버튼
            OutlinedButton(
                onClick = onCancel,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp),
            ) {
                Text(
                    stringResource(R.string.common_cancel),
                    fontSize = 16.sp,
                    color = KcalColors.TextPrimary,
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

// ─── 공통 컴포넌트 ────────────────────────────────────────────────────────────

@Composable
private fun FormLabel(
    text: String,
    required: Boolean,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.padding(bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = text,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = KcalColors.TextPrimary,
        )
        if (required) {
            Text(
                text = stringResource(R.string.common_required_mark),
                fontSize = 14.sp,
                color = KcalColors.AccentGreen,
            )
        } else {
            Text(
                text = stringResource(R.string.common_optional_mark),
                fontSize = 12.sp,
                color = KcalColors.TextTertiary,
            )
        }
    }
}

@Composable
private fun GenderSelector(
    selected: Gender?,
    onSelect: (Gender) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Gender.entries.forEach { gender ->
            val isSelected = gender == selected
            Box(
                modifier =
                    Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (isSelected) KcalColors.AccentGreenLight else KcalColors.Surface,
                        ).border(
                            width = if (isSelected) 1.5.dp else 0.5.dp,
                            color = if (isSelected) KcalColors.AccentGreen else KcalColors.Border,
                            shape = RoundedCornerShape(12.dp),
                        ).clickable { onSelect(gender) },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(gender.labelRes()),
                    fontSize = 15.sp,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (isSelected) KcalColors.AccentGreen else KcalColors.TextTertiary,
                )
            }
        }
    }
}
