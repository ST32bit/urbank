package com.mebanking.app.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// ============================================================
//  Universe Deep Blue – Amber & Violet (Dark Mode)
//  & Royal Sapphire / Cool Slate (Light Mode)
// ============================================================

// ── Universe Deep Blue – Amber & Violet Tokens (Dark Mode) ───
val SpaceNavyTop = Color(0xFF060B19)
val SpaceBlueBottom = Color(0xFF0C1631)

val NebulaViolet = Color(0xFF7C3AED)
val NebulaAmber = Color(0xFFF59E0B)

val CosmicCardSolid = Color(0xFF111C38)
val CosmicCardSurface = CosmicCardSolid.copy(alpha = 0.82f)
val CosmicControlBg = Color(0xFF172547)
val CosmicCardElevated = CosmicControlBg.copy(alpha = 0.85f)
val CosmicInputBg = Color(0xFF0C1631).copy(alpha = 0.78f)
val CosmicNavBarSurface = Color(0xFF070D1F).copy(alpha = 0.94f)

val StellarAmber = Color(0xFFF59E0B)
val SunsetGlow = Color(0xFFFB923C)
val CosmicViolet = Color(0xFF8B5CF6)

val NebulaAccentGradient = Brush.horizontalGradient(
    colors = listOf(CosmicViolet, StellarAmber),
)
val PrimaryCtaGradient = Brush.linearGradient(
    colors = listOf(Color(0xFF1E3A8A), Color(0xFF6D28D9), Color(0xFFD97706)),
)

val TextPrimary = Color(0xFFFFFFFF)
val TextSecondary = Color(0xFF94A3B8)
val IncomeEmerald = Color(0xFF34D399)

val HairlineBorder = Brush.linearGradient(
    colors = listOf(
        CosmicViolet.copy(alpha = 0.30f),
        StellarAmber.copy(alpha = 0.22f),
        Color(0xFF38BDF8).copy(alpha = 0.12f),
    ),
)
val HairlineBorderSelected = Brush.linearGradient(
    colors = listOf(
        CosmicViolet.copy(alpha = 0.75f),
        StellarAmber.copy(alpha = 0.75f),
        Color(0xFF38BDF8).copy(alpha = 0.45f),
    ),
)

// ── Compatibility & Semantic Aliases Across Sub-screens ──────
val CosmicTwilightTop = SpaceNavyTop
val CosmicTwilightBottom = SpaceBlueBottom

val NebulaRoseCopper = NebulaAmber
val NebulaDustyViolet = NebulaViolet
val NebulaCelestialBlue = Color(0xFF1E3A8A)

val ChampagneRose = StellarAmber
val ChampagneMetallicStart = Color(0xFFFDE68A)
val ChampagneMetallicEnd = StellarAmber
val CosmicActionBlue = Color(0xFF1E3A8A)
val CosmicActionCopper = Color(0xFFD97706)

val CosmicActionGradient = PrimaryCtaGradient
val ChampagneMetallicGradient = Brush.horizontalGradient(
    colors = listOf(ChampagneMetallicStart, ChampagneMetallicEnd),
)

val CosmicEmeraldText = IncomeEmerald
val CosmicEmeraldBg = Color(0xFF064E3B).copy(alpha = 0.35f)
val CosmicAmberGold = StellarAmber
val CosmicCrimsonAlert = Color(0xFFEF4444)

val TextPrimaryDark = TextPrimary
val TextSecondaryDark = TextSecondary
val TextPlaceholderDark = Color(0xFF64748B)
val TextOnChampagne = SpaceNavyTop

val CosmicBorderSubtle = CosmicViolet.copy(alpha = 0.22f)
val CosmicBorderActive = StellarAmber.copy(alpha = 0.75f)
val CosmicSwitchOffTrack = CosmicControlBg
val CosmicSwitchOnTrack = StellarAmber

// PRIMARY — Royal Sapphire Light Foundations
val ForestPrimary = Color(0xFF1E3A8A)
val ForestDark = SpaceNavyTop
val ForestMedium = Color(0xFF2642FF)
val EmeraldAccent = Color(0xFF5E5CE6)
val MintNeon = StellarAmber
val MintLight = Color(0xFFDBEAFE)
val MintSurface = Color(0xFFF2F4F8)

// LIGHT THEME FOUNDATIONS — Cool Slate 100 (#F1F5F9) vs Pure White Cards (#FFFFFF)
val ForestBgLight = Color(0xFFF1F5F9)
val ForestCardLight = Color(0xFFFFFFFF)
val ForestTextPrimary = Color(0xFF0F172A)
val ForestTextSecondary = Color(0xFF64748B)
val ForestTextMuted = Color(0xFF94A3B8)
val ForestBorder = Color(0xFFE2E8F0)
val ForestBorderActive = StellarAmber

// DARK THEME FOUNDATIONS — Universe Deep Blue
val ForestDarkBg = SpaceNavyTop
val ForestDarkSurface = CosmicCardSolid
val ForestDarkSurfaceVariant = CosmicControlBg
val ForestDarkText = TextPrimary

// ACCENT — Champagne Gold & Sunset
val GoldLuxury = Color(0xFFD97706)
val GoldLight = Color(0xFFFEF3C7)
val RoseGlow = SunsetGlow

// FEEDBACK
val ErrorRed = CosmicCrimsonAlert
val ErrorContainer = Color(0xFFFEE2E2)

// ── Extra banking surface tokens ──────────────────────────────
val DeepForest = Color(0xFF0A1228)
val DarkBg = Color(0xFF070D1F)
val GlassCardBg = CosmicCardSurface

// ── Legacy compatibility aliases ──
val Teal10 = ForestDark
val Teal20 = CosmicCardSolid
val Teal30 = Color(0xFF1E3A8A)
val Teal40 = ForestPrimary
val Teal80 = StellarAmber
val Teal90 = MintLight

val Sand10 = ForestTextPrimary
val Sand20 = ForestTextSecondary
val Sand90 = Color(0xFFE0E7FF)
val Sand95 = ForestBgLight

val Gold40 = Color(0xFF8A6400)
val Gold80 = Color(0xFFE6C349)

val Error40 = Color(0xFFBA1A1A)
val Error80 = Color(0xFFFFB4AB)
val Error90 = Color(0xFFFFDAD6)

// ── Fintech gradient / semantic aliases ──────────────────────
val NavyPrimary = ForestDark
val NavySecondary = ForestPrimary
val NavyAccent = ForestMedium
val EmeraldSuccess = IncomeEmerald
val EmeraldLight = MintLight
val GoldPremium = GoldLuxury
val SlateBackground = ForestBgLight
val SlateCard = ForestCardLight
