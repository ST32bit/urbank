package com.urbank.app.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

val SpaceNavyTop = Color(0xFF060B19)
val SpaceBlueBottom = Color(0xFF0C1631)

val NebulaSapphire = Color(0xFF1D4ED8)
val NebulaCyan = Color(0xFF0EA5E9)
val NebulaViolet = NebulaSapphire
val NebulaAmber = NebulaCyan

val CosmicCardSolid = Color(0xFF111C38)
val CosmicCardSurface = CosmicCardSolid.copy(alpha = 0.82f)
val CosmicControlBg = Color(0xFF172547)
val CosmicCardElevated = CosmicControlBg.copy(alpha = 0.85f)
val CosmicInputBg = Color(0xFF0C1631).copy(alpha = 0.78f)
val CosmicNavBarSurface = Color(0xFF070D1F).copy(alpha = 0.94f)

val PlatinumIce = Color(0xFFE2E8F0)
val IceMist = Color(0xFFBAE6FD)
val SapphireGlow = Color(0xFF60A5FA)
val StellarCyan = Color(0xFF38BDF8)

val StellarAmber = StellarCyan
val SunsetGlow = SapphireGlow
val CosmicViolet = SapphireGlow

val NebulaAccentGradient = Brush.horizontalGradient(
    colors = listOf(Color(0xFF1D4ED8), Color(0xFF0284C7)),
)
val PrimaryCtaGradient = Brush.linearGradient(
    colors = listOf(Color(0xFF1E3A8A), Color(0xFF2563EB), Color(0xFF0284C7)),
)
val UniverseProgressGradient = Brush.horizontalGradient(
    colors = listOf(Color(0xFF2563EB), Color(0xFF38BDF8)),
)

val TextPrimary = Color(0xFFFFFFFF)
val TextSecondary = Color(0xFF94A3B8)
val IncomeEmerald = Color(0xFF34D399)

val HairlineBorder = Brush.linearGradient(
    colors = listOf(
        Color(0xFF93C5FD).copy(alpha = 0.24f),
        Color(0xFF38BDF8).copy(alpha = 0.14f),
        Color.White.copy(alpha = 0.08f),
    ),
)
val HairlineBorderSelected = Brush.linearGradient(
    colors = listOf(
        Color(0xFF60A5FA).copy(alpha = 0.72f),
        Color(0xFF38BDF8).copy(alpha = 0.65f),
        Color.White.copy(alpha = 0.35f),
    ),
)

val CosmicTwilightTop = SpaceNavyTop
val CosmicTwilightBottom = SpaceBlueBottom

val NebulaRoseCopper = NebulaCyan
val NebulaDustyViolet = NebulaSapphire
val NebulaCelestialBlue = Color(0xFF1E3A8A)

val ChampagneRose = StellarCyan
val ChampagneMetallicStart = Color(0xFFBAE6FD)
val ChampagneMetallicEnd = Color(0xFF7DD3FC)
val CosmicActionBlue = Color(0xFF1E3A8A)
val CosmicActionCopper = Color(0xFF0284C7)

val CosmicActionGradient = PrimaryCtaGradient
val ChampagneMetallicGradient = Brush.horizontalGradient(
    colors = listOf(ChampagneMetallicStart, ChampagneMetallicEnd),
)

val CosmicEmeraldText = IncomeEmerald
val CosmicEmeraldBg = Color(0xFF064E3B).copy(alpha = 0.35f)
val CosmicAmberGold = IceMist
val CosmicCrimsonAlert = Color(0xFFEF4444)

val TextPrimaryDark = TextPrimary
val TextSecondaryDark = TextSecondary
val TextPlaceholderDark = Color(0xFF64748B)
val TextOnChampagne = SpaceNavyTop

val CosmicBorderSubtle = SapphireGlow.copy(alpha = 0.22f)
val CosmicBorderActive = StellarCyan.copy(alpha = 0.72f)
val CosmicSwitchOffTrack = CosmicControlBg
val CosmicSwitchOnTrack = Color(0xFF2563EB)

val ForestPrimary = Color(0xFF1E3A8A)
val ForestDark = SpaceNavyTop
val ForestMedium = Color(0xFF2642FF)
val EmeraldAccent = Color(0xFF5E5CE6)
val MintNeon = StellarAmber
val MintLight = Color(0xFFDBEAFE)
val MintSurface = Color(0xFFF2F4F8)

val ForestBgLight = Color(0xFFF1F5F9)
val ForestCardLight = Color(0xFFFFFFFF)
val ForestTextPrimary = Color(0xFF0F172A)
val ForestTextSecondary = Color(0xFF64748B)
val ForestTextMuted = Color(0xFF94A3B8)
val ForestBorder = Color(0xFFE2E8F0)
val ForestBorderActive = StellarAmber

val ForestDarkBg = SpaceNavyTop
val ForestDarkSurface = CosmicCardSolid
val ForestDarkSurfaceVariant = CosmicControlBg
val ForestDarkText = TextPrimary

val GoldLuxury = Color(0xFFD97706)
val GoldLight = Color(0xFFFEF3C7)
val RoseGlow = SunsetGlow

val ErrorRed = CosmicCrimsonAlert
val ErrorContainer = Color(0xFFFEE2E2)

val DeepForest = Color(0xFF0A1228)
val DarkBg = Color(0xFF070D1F)
val GlassCardBg = CosmicCardSurface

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

val NavyPrimary = ForestDark
val NavySecondary = ForestPrimary
val NavyAccent = ForestMedium
val EmeraldSuccess = IncomeEmerald
val EmeraldLight = MintLight
val GoldPremium = GoldLuxury
val SlateBackground = ForestBgLight
val SlateCard = ForestCardLight
