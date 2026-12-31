package com.black.camera

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.result.ActivityResultLauncher
import androidx.core.content.ContextCompat

fun Context.isCameraPermissionGranted(): Boolean {
    return ContextCompat.checkSelfPermission(
        this,
        Manifest.permission.CAMERA
    ) == PackageManager.PERMISSION_GRANTED
}

fun requestCameraPermission(
    permissionLauncher: ActivityResultLauncher<String>
) {
    permissionLauncher.launch(Manifest.permission.CAMERA)
}
