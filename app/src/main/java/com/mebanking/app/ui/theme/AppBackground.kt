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

    val scrimBrush = when {
        isHero && isDark -> Brush.verticalGradient(
            colors = listOf(
                Color(0x66070B1A),
                Color(0x3D0B1228),
                Color(0xCC060916),
            ),
        )
        isHero && !isDark -> Brush.verticalGradient(
            colors = listOf(
                Color(0xBDF5F6FF),
                Color(0x9CECEEFF),
                Color(0xDAF5F6FF),
            ),
        )
        !isHero && isDark -> Brush.verticalGradient(
            colors = listOf(
                Color(0xB3070B1A),
                Color(0xC70B1228),
                Color(0xB3070B1A),
            ),
        )
        else -> Brush.verticalGradient(
            colors = listOf(
                Color(0xE0F5F6FF),
                Color(0xE8F3F0FF),
                Color(0xE0EEF2FF),
            ),
        )
    }

    Box(modifier = modifier.fillMaxSize()) {
        Image(
            painter = painterResource(
                id = if (isHero) R.drawable.bg_lotus_hero else R.drawable.bg_lotus_ambient,
            ),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(scrimBrush),
        )
        content()
    }
}
