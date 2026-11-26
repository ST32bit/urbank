package com.mebanking.app.ui.theme

import androidx.compose.ui.graphics.Color

// ============================================================
//  Obsidian & Royal Sapphire — Private Banking Palette
//  Authentic, high-contrast, calm & luxurious fintech palette
// ============================================================

// PRIMARY — Royal Sapphire & Banking Emerald
val ForestPrimary = Color(0xFF1D4ED8)          // Royal Sapphire Blue (main CTA, buttons)
val ForestDark = Color(0xFF0B1120)             // Deep Obsidian Navy
val ForestMedium = Color(0xFF1E3A8A)           // Deep Royal Blue
val EmeraldAccent = Color(0xFF10B981)          // Banking Emerald
val MintNeon = Color(0xFF60A5FA)               // Crisp Sky-Sapphire (Dark mode primary)
val MintLight = Color(0xFFDBEAFE)              // Soft Ice-Blue container
val MintSurface = Color(0xFFF1F5F9)            // Clean Slate 100 surface

// LIGHT THEME FOUNDATIONS
val ForestBgLight = Color(0xFFF4F6F9)          // Clean Porcelain Cool-Gray
val ForestCardLight = Color(0xFFFFFFFF)        // Pure White card
val ForestTextPrimary = Color(0xFF0F172A)      // Midnight Ink text
val ForestTextSecondary = Color(0xFF475569)    // Cool Slate secondary
val ForestTextMuted = Color(0xFF94A3B8)        // Muted Silver-Slate
val ForestBorder = Color(0xFFE2E8F0)           // Crisp Hairline Slate border
val ForestBorderActive = Color(0xFF2563EB)     // Active Sapphire border

// DARK THEME TOKENS — Deep Obsidian Charcoal & Gunmetal Slate
val ForestDarkBg = Color(0xFF0E121A)           // Deep Obsidian Charcoal background
val ForestDarkSurface = Color(0xFF161C26)      // Elevated Gunmetal Slate card surface
val ForestDarkSurfaceVariant = Color(0xFF1F2735) // Interactive Graphite surface
val ForestDarkText = Color(0xFFF8FAFC)         // Crisp White-Slate text

// ACCENT — Champagne Gold & Soft Coral
val GoldLuxury = Color(0xFFD97706)             // Warm Champagne Gold
val GoldLight = Color(0xFFFEF3C7)              // Light Gold container
val RoseGlow = Color(0xFFF43F5E)               // Crisp Coral-Rose

// FEEDBACK
val ErrorRed = Color(0xFFEF4444)
val ErrorContainer = Color(0xFFFEE2E2)

// ── Extra banking surface tokens ──────────────────────────────
val DeepForest = Color(0xFF111827)             // Dark Slate 900
val DarkBg = Color(0xFF090D14)                 // Deepest Obsidian tile
val GlassCardBg = Color(0xCC161C26)            // Semi-transparent slate card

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
