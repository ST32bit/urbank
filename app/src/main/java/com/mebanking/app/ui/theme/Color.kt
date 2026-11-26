package com.mebanking.app.ui.theme

import androidx.compose.ui.graphics.Color

// ============================================================
//  Bioluminescent Peony Palette — MEbanking Theme
//  Inspired by deep-midnight indigo/navy + glowing sapphire blue,
//  mystic lavender-violet, coral-rose & warm golden stardust
// ============================================================

// PRIMARY — Sapphire & Mystic Violet (replaces teal/green)
val ForestPrimary = Color(0xFF5B5FE9)          // Royal Indigo-Sapphire (main CTA, buttons)
val ForestDark = Color(0xFF0B1228)             // Deep Midnight Indigo-Navy
val ForestMedium = Color(0xFF4338CA)           // Deep Indigo
val EmeraldAccent = Color(0xFFA855F7)          // Mystic Lavender-Violet accent
val MintNeon = Color(0xFF7DD3FC)               // Luminous Periwinkle-Sky glow
val MintLight = Color(0xFFE0E7FF)              // Soft Indigo-Lavender container
val MintSurface = Color(0xFFF3F0FF)            // Very light Lavender surface

// LIGHT THEME FOUNDATIONS
val ForestBgLight = Color(0xFFF5F6FF)          // Soft Ice-Lavender off-white
val ForestCardLight = Color(0xFFFFFFFF)        // Pure white card
val ForestTextPrimary = Color(0xFF111836)      // Deep Midnight Navy text
val ForestTextSecondary = Color(0xFF525D7A)    // Slate-Indigo secondary
val ForestTextMuted = Color(0xFF8E98B3)        // Muted Periwinkle-gray
val ForestBorder = Color(0xFFDCDFF5)           // Soft Lavender border
val ForestBorderActive = Color(0xFF8B5CF6)     // Active Violet border

// DARK THEME TOKENS — Airy Slate Midnight Indigo (easy to read)
val ForestDarkBg = Color(0xFF1B2340)           // Comfortable Slate Indigo background
val ForestDarkSurface = Color(0xFF253058)      // Elevated Slate-Indigo card surface
val ForestDarkSurfaceVariant = Color(0xFF303D6E) // Brighter interactive surface
val ForestDarkText = Color(0xFFF1F5F9)         // Crisp Ice-White text

// ACCENT — Glowing Coral-Rose & Warm Golden Stardust
val GoldLuxury = Color(0xFFF59E0B)             // Warm Golden Stardust
val GoldLight = Color(0xFFFFF8E1)              // Light Gold container
val RoseGlow = Color(0xFFFB7185)               // Glowing Coral-Rose (flower core)

// FEEDBACK
val ErrorRed = Color(0xFFEF4444)
val ErrorContainer = Color(0xFFFEE2E2)

// ── Extra Peony-specific surface tokens ──────────────────────
val DeepForest = Color(0xFF141B38)             // Mid-dark Indigo-Violet
val DarkBg = Color(0xFF090E21)                 // Dark surface tile
val GlassCardBg = Color(0xCC253058)            // Semi-transparent glass card

// ── Legacy compatibility aliases (keep names, change values) ──
val Teal10 = ForestDark
val Teal20 = Color(0xFF162042)
val Teal30 = Color(0xFF243063)
val Teal40 = ForestPrimary
val Teal80 = MintNeon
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
val EmeraldSuccess = Color(0xFF10B981)         // Keep emerald for positive/success indicators
val EmeraldLight = MintLight
val GoldPremium = GoldLuxury
val SlateBackground = ForestBgLight
val SlateCard = ForestCardLight
val SlateTextPrimary = ForestTextPrimary
val SlateTextSecondary = ForestTextSecondary
val SlateTextMuted = ForestTextMuted
