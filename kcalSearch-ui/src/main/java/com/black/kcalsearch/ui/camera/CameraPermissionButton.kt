package com.black.kcalsearch.ui.camera

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.black.camera.isCameraPermissionGranted
import com.black.camera.requestCameraPermission
import com.black.kcalsearch.resources.R

@Composable
fun CameraPermissionButton(
    onPermissionGranted: () -> Unit
) {
    val context = LocalContext.current

    // remember를 사용하여 권한 상태를 저장하고 UI를 업데이트합니다.
    var hasPermission by remember { mutableStateOf(context.isCameraPermissionGranted()) }

    // 권한 요청 결과를 처리하는 launcher를 등록합니다.
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted ->
            hasPermission = isGranted
            if (isGranted) {
                onPermissionGranted()
            }
        }
    )

    Button(
        onClick = {
            if (hasPermission) {
                // 이미 권한이 있으면 카메라 로직 바로 실행
                onPermissionGranted()
            } else {
                // 권한이 없으면 요청
                requestCameraPermission(permissionLauncher)
            }
        },
        modifier = Modifier
            .padding(end = 16.dp)
    ) {
        Text(text = stringResource(R.string.camera_open_button))
    }
}
