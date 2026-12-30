package com.black.kcalsearch.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.black.kcalsearch.resources.R
import com.black.kcalsearch.ui.theme.KcalColors
import com.black.kcalsearch.ui.theme.KcalSearchTheme

/**
 * 측정 버튼 탭 시 노출되는 옵션 시트.
 *
 * 3가지 진입 방법(사진촬영/이미지 불러오기/텍스트 검색) 중 하나를 선택한 뒤
 * 이후 동작(navigation, permission 요청 등)은 각 콜백에서 수행한다.
 *
 * Compose Material 3 ModalBottomSheet 기반 — 시트 바깥 터치 / 드래그 다운 / 백 버튼으로
 * 닫을 수 있으며, 모든 경우 onDismiss가 호출된다.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MeasureOptionsSheet(
    onDismiss: () -> Unit,
    onTakePhoto: () -> Unit,
    onPickFromGallery: () -> Unit,
    onSearchText: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = KcalColors.Surface,
        modifier = modifier,
    ) {
        MeasureOptionsContent(
            onTakePhoto = onTakePhoto,
            onPickFromGallery = onPickFromGallery,
            onSearchText = onSearchText,
        )
    }
}

@Composable
private fun MeasureOptionsContent(
    onTakePhoto: () -> Unit,
    onPickFromGallery: () -> Unit,
    onSearchText: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Text(
            text = stringResource(R.string.measure_options_title),
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = KcalColors.TextSecondary,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
        )

        Spacer(modifier = Modifier.height(4.dp))

        MeasureOptionRow(
            label = stringResource(R.string.measure_option_camera),
            onClick = onTakePhoto,
        )
        HorizontalDivider(color = KcalColors.Divider, thickness = 0.5.dp)
        MeasureOptionRow(
            label = stringResource(R.string.measure_option_gallery),
            onClick = onPickFromGallery,
        )
        HorizontalDivider(color = KcalColors.Divider, thickness = 0.5.dp)
        MeasureOptionRow(
            label = stringResource(R.string.measure_option_text),
            onClick = onSearchText,
        )

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun MeasureOptionRow(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            color = KcalColors.TextPrimary,
        )
        Text(
            text = "›",
            fontSize = 20.sp,
            color = KcalColors.Chevron,
        )
    }
}

// ─── Preview ──────────────────────────────────────────────────────────────────

@Preview(showBackground = true, locale = "ko")
@Composable
private fun MeasureOptionsContentPreview() {
    KcalSearchTheme {
        MeasureOptionsContent(
            onTakePhoto = {},
            onPickFromGallery = {},
            onSearchText = {},
        )
    }
}
