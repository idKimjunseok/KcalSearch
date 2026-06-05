package com.black.retrofit.urlprovider

import android.os.Build

internal class UrlProviderImpl : UrlProvider {

    override fun getApiUrl(): String =
        if (isEmulator()) {
            "http://10.0.2.2:8000/"       // 에뮬레이터 → 호스트 PC localhost
        } else {
            "http://192.168.1.152:8000/"  // 실제 기기 → 개발 PC LAN IP
        }

    // 단일 조건(contains("generic"))은 픽셀 에뮬레이터 등에서 false가 될 수 있어
    // 여러 Build 프로퍼티를 함께 확인한다.
    private fun isEmulator(): Boolean =
        Build.FINGERPRINT.startsWith("generic") ||
            Build.FINGERPRINT.startsWith("unknown") ||
            Build.FINGERPRINT.contains("emulator") ||
            Build.MODEL.contains("Emulator") ||
            Build.MODEL.contains("Android SDK built for x86") ||
            Build.MODEL.contains("google_sdk") ||
            Build.MANUFACTURER.contains("Genymotion") ||
            Build.PRODUCT.contains("sdk") ||
            Build.PRODUCT.contains("emulator") ||
            (Build.BRAND.startsWith("generic") && Build.DEVICE.startsWith("generic"))
}
