package com.mebanking.app.ui.theme

import androidx.compose.ui.graphics.Color

// ============================================================
//  Bioluminescent Lotus Palette — MEbanking Theme
//  Inspired by deep-midnight teal/navy + glowing cyan/purple
//  with warm golden-amber bokeh accents
// ============================================================

// PRIMARY — Lotus Teal-Cyan (replaces Forest Green)
val ForestPrimary = Color(0xFF00B4CC)          // Bright teal-cyan (main CTA, buttons)
val ForestDark = Color(0xFF041C22)             // Midnight teal-navy (was Deep Pine)
val ForestMedium = Color(0xFF007B8E)           // Mid teal (was Medium Forest)
val EmeraldAccent = Color(0xFF7C4DDB)          // Purple-violet accent (was Vibrant Emerald)
val MintNeon = Color(0xFF00E5FF)               // Electric cyan glow (was SwiftBank Mint)
val MintLight = Color(0xFFB2EBF2)              // Light cyan container (was Soft Mint)
val MintSurface = Color(0xFFE0F7FA)            // Very light cyan surface (was Fresh Mint)

// LIGHT THEME FOUNDATIONS
val ForestBgLight = Color(0xFFF0FDFF)          // Ice-blue off-white (was green tint)
val ForestCardLight = Color(0xFFFFFFFF)        // Pure white card
val ForestTextPrimary = Color(0xFF012B35)      // Deep teal-navy text (was Deep Pine)
val ForestTextSecondary = Color(0xFF546E7A)    // Blue-grey secondary
val ForestTextMuted = Color(0xFF90A4AE)        // Muted blue-grey
val ForestBorder = Color(0xFFB2EBF2)           // Cyan border (was subtle green)
val ForestBorderActive = Color(0xFF00E5FF)     // Active cyan border

// DARK THEME TOKENS — Midnight Lotus depths
val ForestDarkBg = Color(0xFF031215)           // Deepest background (#031215)
val ForestDarkSurface = Color(0xFF041C22)      // Dark teal card surface
val ForestDarkSurfaceVariant = Color(0xFF0A2830) // Slightly lighter surface
val ForestDarkText = Color(0xFFE0F7FA)         // Off-white cyan text

// ACCENT — Warm Golden Bokeh (replaces no change — gold stays)
val GoldLuxury = Color(0xFFE8A020)             // Warm amber/gold bokeh
val GoldLight = Color(0xFFFFF8E1)              // Light gold container

// FEEDBACK
val ErrorRed = Color(0xFFEF4444)
val ErrorContainer = Color(0xFFFEE2E2)

// ── Extra Lotus-specific surface tokens ──────────────────────
val DeepForest = Color(0xFF072226)             // Mid-dark teal (ambient bg)
val DarkBg = Color(0xFF041418)                 // Dark surface tile
val GlassCardBg = Color(0x99072226)            // Semi-transparent glass card

// ── Legacy compatibility aliases (keep names, change values) ──
val Teal10 = ForestDark                        // was ForestDark (green) → now teal-navy
val Teal20 = Color(0xFF06303C)
val Teal30 = Color(0xFF084B5A)
val Teal40 = ForestPrimary                     // now teal-cyan
val Teal80 = MintNeon                          // now electric cyan
val Teal90 = MintLight                         // now light cyan

val Sand10 = ForestTextPrimary
val Sand20 = ForestTextSecondary
val Sand90 = Color(0xFFE0F7FA)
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
val EmeraldSuccess = Color(0xFF00C853)         // Keep green only for success states
val EmeraldLight = MintLight
val GoldPremium = GoldLuxury
val SlateBackground = ForestBgLight
val SlateCard = ForestCardLight
val SlateTextPrimary = ForestTextPrimary
val SlateTextSecondary = ForestTextSecondary
val SlateTextMuted = ForestTextMuted
