package com.mebanking.app.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/**
 * Global ambient backdrop wrapper for MEbanking.
 * Renders Soft Cosmic Rose-Nebula in Dark Mode and soft Cool Slate / Sapphire Pearl in Light Mode.
 */
@Composable
fun AppAmbientBackground(
    isHero: Boolean = false,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val isDark = rememberIsDarkTheme()

    if (isDark) {
        Box(modifier = modifier.fillMaxSize()) {
            CosmicNebulaBackground(modifier = Modifier.fillMaxSize())
            content()
        }
    } else {
        val lightBrush = if (isHero) {
            Brush.verticalGradient(
                colors = listOf(
                    Color(0xFFEFF6FF),
                    Color(0xFFF4F6F9),
                    Color(0xFFF8FAFC),
                ),
            )
        } else {
            Brush.verticalGradient(
                colors = listOf(
                    Color(0xFFF1F5F9),
                    Color(0xFFEEF2F6),
                    Color(0xFFF1F5F9),
                ),
            )
        }

        Box(
            modifier = modifier
                .fillMaxSize()
                .background(lightBrush),
        ) {
            content()
        }
    }
}
