package com.black.kcalsearch.ui.screen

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.black.kcalsearch.domain.model.Gender
import com.black.kcalsearch.domain.model.UserProfile
import com.black.kcalsearch.ui.viewmodel.UserProfileViewModel

// ─── Design tokens ────────────────────────────────────────────────────────────

private val MiBgGray        = Color(0xFFF5F5F5)
private val MiCardWhite     = Color.White
private val MiBorder        = Color(0xFFEBEBEB)
private val MiAccentGreen   = Color(0xFF1D9E75)
private val MiGreenLight    = Color(0xFFE8F5EE)
private val MiTextPrimary   = Color(0xFF1A1A1A)
private val MiTextSecondary = Color(0xFF9E9E9E)
private val MiTrackGray     = Color(0xFFEEEEEE)
private val MiErrorRed      = Color(0xFFD85A30)
private val MiDivider       = Color(0xFFF0EEE8)

// ─── Screen ───────────────────────────────────────────────────────────────────

@Composable
fun MyInfoScreen(
    onNavigateBack: () -> Unit = {},
    viewModel: UserProfileViewModel = hiltViewModel(),
    modifier: Modifier = Modifier,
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
        modifier = modifier
            .fillMaxSize()
            .background(MiBgGray)
            .verticalScroll(rememberScrollState()),
    ) {
        // ── 헤더 ─────────────────────────────────────────────────────────────
        MyInfoHeader(
            isEditMode = isEditMode,
            onBack = onNavigateBack,
        )

        when {
            uiState.isLoading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MiAccentGreen)
                }
            }
            isEditMode -> {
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
                )
            }
            else -> {
                MyInfoViewContent(
                    profile = uiState.profile,
                    onEdit = { isEditMode = true },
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
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "‹",
            fontSize = 24.sp,
            color = MiTextPrimary,
            modifier = Modifier
                .clickable(onClick = onBack)
                .padding(end = 12.dp),
        )
        Text(
            text = if (isEditMode) "내정보 수정" else "내정보",
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            color = MiTextPrimary,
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
                text = "아직 입력된 정보가 없어요",
                fontSize = 15.sp,
                color = MiTextSecondary,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "수정하기를 눌러 정보를 입력해 보세요",
                fontSize = 13.sp,
                color = MiTextSecondary,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
            Spacer(modifier = Modifier.height(32.dp))
        } else {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MiCardWhite),
                border = androidx.compose.foundation.BorderStroke(0.5.dp, MiBorder),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            ) {
                Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                    InfoRow(label = "이름", value = profile.nickname)
                    HorizontalDivider(color = MiDivider, thickness = 0.5.dp)
                    InfoRow(label = "나이", value = "${profile.age}세")
                    HorizontalDivider(color = MiDivider, thickness = 0.5.dp)
                    InfoRow(label = "성별", value = profile.gender.displayName)
                    HorizontalDivider(color = MiDivider, thickness = 0.5.dp)
                    InfoRow(
                        label = "키",
                        value = profile.heightCm?.let { "%.1fcm".format(it) } ?: "미설정",
                        valueMuted = profile.heightCm == null,
                    )
                    HorizontalDivider(color = MiDivider, thickness = 0.5.dp)
                    InfoRow(
                        label = "몸무게",
                        value = profile.weightKg?.let { "%.1fkg".format(it) } ?: "미설정",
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
            colors = ButtonDefaults.buttonColors(containerColor = MiAccentGreen),
        ) {
            Text("수정하기", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun InfoRow(
    label: String,
    value: String,
    valueMuted: Boolean = false,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            fontSize = 15.sp,
            color = MiTextPrimary,
            fontWeight = FontWeight.Medium,
        )
        Text(
            text = value,
            fontSize = 15.sp,
            color = if (valueMuted) MiTextSecondary else MiTextPrimary,
        )
    }
}

// ─── 편집 화면 ────────────────────────────────────────────────────────────────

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
    var age      by rememberSaveable { mutableStateOf(profile?.age?.toString() ?: "") }
    var gender   by rememberSaveable { mutableStateOf(profile?.gender) }
    var height   by rememberSaveable { mutableStateOf(profile?.heightCm?.toString() ?: "") }
    var weight   by rememberSaveable { mutableStateOf(profile?.weightKg?.toString() ?: "") }

    // 유효성 검사
    val isNicknameValid = nickname.isNotBlank()
    val isAgeValid      = age.toIntOrNull()?.let { it in 1..120 } ?: false
    val isGenderValid   = gender != null
    val canSave         = isNicknameValid && isAgeValid && isGenderValid && !isSaving

    Column(modifier = modifier.padding(horizontal = 16.dp)) {

        // 이름 *
        FormLabel(text = "이름", required = true)
        OutlinedTextField(
            value = nickname,
            onValueChange = { nickname = it },
            placeholder = { Text("이름을 입력해 주세요", color = MiTextSecondary) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(16.dp))

        // 나이 *
        FormLabel(text = "나이", required = true)
        OutlinedTextField(
            value = age,
            onValueChange = { if (it.length <= 3) age = it.filter { c -> c.isDigit() } },
            placeholder = { Text("나이를 입력해 주세요", color = MiTextSecondary) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(16.dp))

        // 성별 *
        FormLabel(text = "성별", required = true)
        GenderSelector(
            selected = gender,
            onSelect = { gender = it },
        )
        Spacer(modifier = Modifier.height(16.dp))

        // 키 (선택사항)
        FormLabel(text = "키", required = false)
        OutlinedTextField(
            value = height,
            onValueChange = { height = it.filter { c -> c.isDigit() || c == '.' } },
            placeholder = { Text("cm 단위로 입력해 주세요", color = MiTextSecondary) },
            suffix = { Text("cm", color = MiTextSecondary) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(16.dp))

        // 몸무게 (선택사항)
        FormLabel(text = "몸무게", required = false)
        OutlinedTextField(
            value = weight,
            onValueChange = { weight = it.filter { c -> c.isDigit() || c == '.' } },
            placeholder = { Text("kg 단위로 입력해 주세요", color = MiTextSecondary) },
            suffix = { Text("kg", color = MiTextSecondary) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
        )

        // 저장 에러 메시지
        if (saveError != null) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(text = saveError, fontSize = 13.sp, color = MiErrorRed)
        }

        Spacer(modifier = Modifier.height(28.dp))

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
            colors = ButtonDefaults.buttonColors(
                containerColor = MiAccentGreen,
                disabledContainerColor = MiTrackGray,
            ),
        ) {
            if (isSaving) {
                CircularProgressIndicator(
                    color = Color.White,
                    modifier = Modifier.width(22.dp).height(22.dp),
                    strokeWidth = 2.5.dp,
                )
            } else {
                Text("저장하기", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // 취소 버튼
        OutlinedButton(
            onClick = onCancel,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(14.dp),
        ) {
            Text("취소", fontSize = 16.sp, color = MiTextPrimary)
        }

        Spacer(modifier = Modifier.height(24.dp))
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
        Text(text = text, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = MiTextPrimary)
        if (required) {
            Text(text = " *", fontSize = 14.sp, color = MiAccentGreen)
        } else {
            Text(text = " (선택사항)", fontSize = 12.sp, color = MiTextSecondary)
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
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isSelected) MiGreenLight else MiCardWhite)
                    .border(
                        width = if (isSelected) 1.5.dp else 0.5.dp,
                        color = if (isSelected) MiAccentGreen else MiBorder,
                        shape = RoundedCornerShape(12.dp),
                    )
                    .clickable { onSelect(gender) },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = gender.displayName,
                    fontSize = 15.sp,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (isSelected) MiAccentGreen else MiTextSecondary,
                )
            }
        }
    }
}
