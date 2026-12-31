package com.black.kcalsearch.ui.screen

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.black.camera.CameraManager
import com.black.kcalsearch.ui.theme.KcalSearchTheme

/**
 * 측정 옵션 시트의 "사진 촬영" 옵션 진입 후 노출되는 in-app 카메라 뷰.
 *
 * `:camera` 모듈의 [CameraManager]를 사용해 CameraX 프리뷰를 띄우고, 캡처 버튼 탭 시
 * MediaStore에 jpg를 저장한 뒤 [onCaptured]에 그 URI를 전달한다.
 *
 * 좌상단 X 버튼 또는 [onDismiss]로 뷰를 닫을 수 있다.
 */
@Composable
fun CameraCaptureView(
    onCaptured: (Uri) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // PreviewView는 Compose 트리에서 한 번만 생성한다.
    val previewView = remember { PreviewView(context) }

    // CameraManager 생성과 동시에 카메라 시작. 화면 이탈 시 shutdown.
    val cameraManager = remember(previewView, lifecycleOwner) {
        CameraManager(context, lifecycleOwner, previewView).also { it.startCamera() }
    }
    DisposableEffect(cameraManager) {
        onDispose { cameraManager.shutdown() }
    }

    // 하드웨어 백 버튼 → 카메라만 닫고 이벤트 소비.
    // 컴포저블이 composition에 있을 때만 활성화되므로 화면 이탈 후 자동 해제됨.
    BackHandler { onDismiss() }

    CameraCaptureContent(
        onCapture = { cameraManager.takePicture(onImageSaved = onCaptured) },
        onDismiss = onDismiss,
        modifier = modifier,
    ) {
        AndroidView(
            factory = { previewView },
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@Composable
private fun CameraCaptureContent(
    onCapture: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    viewfinder: @Composable () -> Unit,
) {
    Box(modifier = modifier.background(Color.Black)) {
        viewfinder()

        // ── 좌상단 닫기 버튼 ─────────────────────────────────────────────────
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 12.dp, top = 12.dp)
                .size(40.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.45f))
                .clickable(onClick = onDismiss),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "✕",
                color = Color.White,
                fontSize = 18.sp,
            )
        }

        // ── 하단 중앙 캡처 버튼 (이중 링 — 외곽 흰 테두리 + 안 흰 원) ─────────
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 32.dp)
                .size(72.dp)
                .clip(CircleShape)
                .border(width = 3.dp, color = Color.White, shape = CircleShape)
                .padding(6.dp)
                .clip(CircleShape)
                .background(Color.White)
                .clickable(onClick = onCapture),
        )
    }
}

// ─── Preview ──────────────────────────────────────────────────────────────────

@Preview(locale = "ko")
@Composable
private fun CameraCaptureContentPreview() {
    KcalSearchTheme {
        CameraCaptureContent(
            onCapture = {},
            onDismiss = {},
            modifier = Modifier.fillMaxSize(),
            viewfinder = {},
        )
    }
}
