package com.black.kcalsearch.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * 앱 전역 시맨틱 컬러 팔레트.
 * 새로운 색을 추가할 때는 시맨틱 이름(역할 기반)으로 정의하고,
 * 스크린 내에서 로컬 private val 색상 정의를 만들지 않는다.
 */
object KcalColors {
    // ── Backgrounds ──────────────────────────────────────────────────────────
    val BgPage = Color(0xFFF5F5F5)
    val BgPageWarm = Color(0xFFF7F7F5)
    val Surface = Color.White
    val SurfaceVariant = Color(0xFFF0F0F0)

    // ── Borders / Dividers ───────────────────────────────────────────────────
    val Border = Color(0xFFEBEBEB)
    val Divider = Color(0xFFF0EEE8)
    val Track = Color(0xFFEEEEEE)

    // ── Text ─────────────────────────────────────────────────────────────────
    val TextPrimary = Color(0xFF1A1A1A)
    val TextSecondary = Color(0xFF6B6B6B)
    val TextTertiary = Color(0xFF9E9E9E)
    val TextHint = Color(0xFFAAAAAA)
    val Chevron = Color(0xFFCCCCCC)

    // ── Brand / Accent ───────────────────────────────────────────────────────
    val AccentGreen = Color(0xFF1D9E75)
    val AccentGreenLight = Color(0xFFE8F5EE)
    val PrimaryBlue = Color(0xFF4A90D9)

    // ── Macro nutrients ──────────────────────────────────────────────────────
    val MacroProtein = Color(0xFF378ADD)
    val MacroCarbs = Color(0xFFEF9F27)
    val MacroFat = Color(0xFFD85A30)

    // ── Status ───────────────────────────────────────────────────────────────
    val Warning = Color(0xFFE89A29)
    val WarningBg = Color(0xFFFFF6E9)
    val Error = Color(0xFFD85A30)
    val ErrorBg = Color(0xFFFFF0EC)
    val Success = Color(0xFF4CAF50)

    // ── AI Brand ─────────────────────────────────────────────────────────────
    val BrandGemini = Color(0xFF1D9E75) // = AccentGreen
    val BrandClaude = Color(0xFF7B61FF)
}
