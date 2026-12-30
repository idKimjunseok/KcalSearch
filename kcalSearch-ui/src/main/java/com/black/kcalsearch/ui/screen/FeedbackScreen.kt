package com.black.kcalsearch.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.black.kcalsearch.resources.R
import com.black.kcalsearch.ui.theme.KcalColors
import com.black.kcalsearch.ui.theme.KcalSearchTheme
import com.black.kcalsearch.ui.viewmodel.FEEDBACK_MIN_LENGTH
import com.black.kcalsearch.ui.viewmodel.FeedbackUiState
import com.black.kcalsearch.ui.viewmodel.FeedbackViewModel

// ─── Screen ───────────────────────────────────────────────────────────────────

@Composable
fun FeedbackScreen(
    modifier: Modifier = Modifier,
    onNavigateBack: () -> Unit = {},
    viewModel: FeedbackViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.sendSuccess) {
        if (uiState.sendSuccess) {
            onNavigateBack()
        }
    }

    FeedbackContent(
        uiState = uiState,
        onMessageChange = viewModel::updateMessage,
        onSend = viewModel::send,
        onNavigateBack = onNavigateBack,
        modifier = modifier,
    )
}

@Composable
private fun FeedbackContent(
    uiState: FeedbackUiState,
    onMessageChange: (String) -> Unit,
    onSend: () -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier =
            modifier
                .fillMaxSize()
                .background(KcalColors.BgPage)
                .imePadding(),
    ) {
        MyInfoHeader(
            title = stringResource(R.string.feedback_title),
            onBack = onNavigateBack,
        )

        Column(modifier = Modifier.weight(1f).padding(horizontal = 16.dp)) {
            Text(
                text = stringResource(R.string.feedback_intro),
                fontSize = 13.sp,
                color = KcalColors.TextTertiary,
            )
            Spacer(modifier = Modifier.height(20.dp))

            OutlinedTextField(
                value = uiState.message,
                onValueChange = onMessageChange,
                placeholder = {
                    Text(
                        stringResource(R.string.feedback_placeholder),
                        color = KcalColors.TextTertiary,
                    )
                },
                shape = RoundedCornerShape(12.dp),
                colors =
                    OutlinedTextFieldDefaults.colors(
                        focusedTextColor = KcalColors.TextPrimary,
                        unfocusedTextColor = KcalColors.TextPrimary,
                        cursorColor = KcalColors.AccentGreen,
                        focusedBorderColor = KcalColors.AccentGreen,
                        unfocusedBorderColor = KcalColors.Border,
                    ),
                modifier = Modifier.fillMaxWidth().heightIn(min = 160.dp),
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.feedback_length_format, uiState.message.length, FEEDBACK_MIN_LENGTH),
                fontSize = 12.sp,
                color = KcalColors.TextTertiary,
            )

            if (uiState.sendError != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(text = uiState.sendError.orEmpty(), fontSize = 13.sp, color = KcalColors.Error)
            }
        }

        Column(
            modifier =
                Modifier
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 12.dp),
        ) {
            Button(
                onClick = onSend,
                enabled = uiState.canSend,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors =
                    ButtonDefaults.buttonColors(
                        containerColor = KcalColors.AccentGreen,
                        disabledContainerColor = KcalColors.Track,
                    ),
            ) {
                if (uiState.isSending) {
                    CircularProgressIndicator(
                        color = Color.White,
                        modifier = Modifier.height(22.dp),
                        strokeWidth = 2.5.dp,
                    )
                } else {
                    Text(
                        stringResource(R.string.feedback_send),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedButton(
                onClick = onNavigateBack,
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

// ─── Preview ──────────────────────────────────────────────────────────────────

@Preview(showBackground = true, locale = "ko")
@Composable
private fun FeedbackContentPreview() {
    KcalSearchTheme {
        FeedbackContent(
            uiState =
                FeedbackUiState(
                    message = "음식 사진을 여러 장 한 번에 분석할 수 있으면 정말 편리할 것 같아요!",
                ),
            onMessageChange = {},
            onSend = {},
            onNavigateBack = {},
        )
    }
}
