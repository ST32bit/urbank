package com.mebanking.app.ui.theme

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.mebanking.app.R

/**
 * Global bioluminescent lotus backdrop wrapper for MEbanking.
 *
 * Uses [R.drawable.bg_lotus_hero] on hero entry screens ([isHero] = true) and
 * [R.drawable.bg_lotus_ambient] as a calm ambient wallpaper across the rest of the app,
 * with an adaptive light/dark scrim to guarantee text and card legibility.
 */
@Composable
fun AppAmbientBackground(
    isHero: Boolean = false,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val currentThemeMode by ThemeManager.themeMode.collectAsState()
    val isDark = when (currentThemeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }

    val backgroundBrush = when {
        isHero && isDark -> Brush.verticalGradient(
            colors = listOf(
                Color(0xFF0B1120),
                Color(0xFF0E1422),
                Color(0xFF090D16),
            ),
        )
        isHero && !isDark -> Brush.verticalGradient(
            colors = listOf(
                Color(0xFFEFF6FF),
                Color(0xFFF4F6F9),
                Color(0xFFF8FAFC),
            ),
        )
        !isHero && isDark -> Brush.verticalGradient(
            colors = listOf(
                Color(0xFF0E121A),
                Color(0xFF101622),
                Color(0xFF0E121A),
            ),
        )
        else -> Brush.verticalGradient(
            colors = listOf(
                Color(0xFFF4F6F9),
                Color(0xFFF8FAFC),
                Color(0xFFF4F6F9),
            ),
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundBrush),
    ) {
        content()
    }
}
