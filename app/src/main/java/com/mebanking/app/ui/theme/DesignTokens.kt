package com.mebanking.app.ui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * ME Banking Design System Tokens (4/8pt grid, 50-900 brand scale, semantic,
 * surface/outline, elevation, radius, and motion timings).
 */
object MEDesignTokens {

    // ── Brand Scale (50..900) — Aligned with Figma Banking UI Kit ──────────
    val Brand50 = Color(0xFFF5F5FC)
    val Brand100 = Color(0xFFBAC3FF)
    val Brand200 = Color(0xFF93C5FD)
    val Brand300 = Color(0xFF60A5FA)
    val Brand400 = Color(0xFF5E5CE6)
    val Brand500 = Color(0xFF3D56FB)
    val Brand600 = Color(0xFF2642FF)
    val Brand700 = Color(0xFF1D4ED8)
    val Brand800 = Color(0xFF1C2439)
    val Brand900 = Color(0xFF0F172A)

    // ── Figma UI Kit Pastel Tile Gradients (Demo09) ─────────────────────────
    val TileCoralStart = Color(0xFFFF8787)
    val TileCoralEnd = Color(0xFFA73131)
    val TileAmberStart = Color(0xFFFFCF87)
    val TileAmberEnd = Color(0xFFA27430)
    val TileCyanStart = Color(0xFF87F0FF)
    val TileCyanEnd = Color(0xFF298693)
    val TileLavenderStart = Color(0xFFE09FFF)
    val TileLavenderEnd = Color(0xFF9137BC)

    // ── Champagne Gold Accent (VIP & EMV) ───────────────────────────────────
    val Gold100 = Color(0xFFFEF3C7)
    val Gold300 = Color(0xFFFDE68A)
    val Gold500 = Color(0xFFF59E0B)
    val Gold700 = Color(0xFFD97706)

    // ── Semantic Colors ─────────────────────────────────────────────────────
    val Success = Color(0xFF10B981)
    val SuccessLight = Color(0xFFD1FAE5)
    val SuccessOnDark = Color(0xFF34D399)

    val Warning = Color(0xFFF59E0B)
    val WarningLight = Color(0xFFFEF3C7)
    val WarningOnDark = Color(0xFFFBBF24)

    val Error = Color(0xFFEF4444)
    val ErrorLight = Color(0xFFFEE2E2)
    val ErrorOnDark = Color(0xFFF87171)

    val Info = Color(0xFF0EA5E9)
    val InfoLight = Color(0xFFE0F2FE)
    val InfoOnDark = Color(0xFF38BDF8)

    // ── Surface & Outline (Light / Dark) — Cool Slate #F1F5F9 & Pure White ──
    val BgLight = Color(0xFFF1F5F9)
    val SurfaceLight = Color(0xFFFFFFFF)
    val SurfaceVariantLight = Color(0xFFF1F5F9)
    val OutlineLight = Color(0xFFE2E8F0)

    // ── Brand Header Backdrop (Midnight Navy #0F172A -> #1E293B) ────────────
    val HeaderNavyTop = Color(0xFF0F172A)
    val HeaderNavyMid = Color(0xFF162033)
    val HeaderNavyBottom = Color(0xFF1E293B)

    val BgDark = Color(0xFF060B19)
    val SurfaceDark = Color(0xFF111C38)
    val SurfaceVariantDark = Color(0xFF172547)
    val OutlineDark = Color(0xFF28355E)

    // ── Universe Deep Blue – Amber & Violet Dark Mode Tokens ─────────────────
    val CosmicBgTop = Color(0xFF060B19)
    val CosmicBgBottom = Color(0xFF0C1631)
    val CosmicCard = Color(0xFF111C38).copy(alpha = 0.82f)
    val CosmicElevated = Color(0xFF172547).copy(alpha = 0.85f)
    val ChampagneRose = Color(0xFFF59E0B)
    val ChampagneStart = Color(0xFFFDE68A)
    val ChampagneEnd = Color(0xFFF59E0B)
    val CosmicBorderSubtle = Color(0xFF8B5CF6).copy(alpha = 0.22f)
    val CosmicBorderActive = Color(0xFFF59E0B).copy(alpha = 0.75f)

    // ── 4/8pt Spacing Scale ─────────────────────────────────────────────────
    val Space4: Dp = 4.dp
    val Space8: Dp = 8.dp
    val Space12: Dp = 12.dp
    val Space16: Dp = 16.dp
    val Space20: Dp = 20.dp
    val Space24: Dp = 24.dp
    val Space32: Dp = 32.dp

    // ── Corner Radius Scale ─────────────────────────────────────────────────
    val Radius8: Dp = 8.dp
    val Radius12: Dp = 12.dp
    val Radius16: Dp = 16.dp
    val Radius20: Dp = 20.dp
    val Radius24: Dp = 24.dp
    val RadiusFull: Dp = 999.dp

    // ── Elevation Scale (3-4 levels) ────────────────────────────────────────
    val Elevation0: Dp = 0.dp
    val Elevation1: Dp = 1.dp
    val Elevation2: Dp = 3.dp
    val Elevation3: Dp = 8.dp

    // ── Motion Scale (ms + standard easing) ─────────────────────────────────
    const val DurationFast = 150
    const val DurationNormal = 250
    const val DurationSlow = 400
    val EaseStandard: Easing = CubicBezierEasing(0.2f, 0.0f, 0.0f, 1.0f)
    val EaseEmphasized: Easing = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1.0f)
}
