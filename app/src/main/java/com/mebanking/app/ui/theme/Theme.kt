package com.mebanking.app.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val LightColorScheme = lightColorScheme(
    primary = ForestPrimary,
    onPrimary = Color.White,
    primaryContainer = MintLight,
    onPrimaryContainer = ForestDark,
    secondary = EmeraldAccent,
    onSecondary = Color.White,
    secondaryContainer = MintSurface,
    onSecondaryContainer = ForestDark,
    tertiary = GoldLuxury,
    onTertiary = Color.White,
    background = ForestBgLight,
    onBackground = ForestTextPrimary,
    surface = ForestCardLight,
    onSurface = ForestTextPrimary,
    surfaceVariant = Color(0xFFECEEFF),
    onSurfaceVariant = ForestTextSecondary,
    outline = ForestBorder,
    outlineVariant = Color(0xFFE2E6FA),
    error = ErrorRed,
    onError = Color.White,
    errorContainer = ErrorContainer,
    onErrorContainer = Color(0xFF991B1B),
)

private val DarkColorScheme = darkColorScheme(
    primary = MintNeon,
    onPrimary = ForestDark,
    primaryContainer = ForestDarkSurfaceVariant,
    onPrimaryContainer = MintLight,
    secondary = EmeraldAccent,
    onSecondary = Color.White,
    background = ForestDarkBg,
    onBackground = ForestDarkText,
    surface = ForestDarkSurface,
    onSurface = ForestDarkText,
    surfaceVariant = ForestDarkSurfaceVariant,
    onSurfaceVariant = Color(0xFFCBD5E1),
    outline = Color(0xFF47558C),
    outlineVariant = Color(0xFF364270),
    error = ErrorRed,
    onError = Color.White,
    errorContainer = Color(0xFF7F1D1D),
    onErrorContainer = Color(0xFFFECACA),
)

/**
 * Brand theme for MEbanking — Bioluminescent Lotus: midnight teal-navy, cyan glow, warm gold bokeh.
 */
@Composable
fun MEbankingTheme(
    darkTheme: Boolean = when (ThemeManager.themeMode.collectAsState().value) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    },
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content,
    )
}
