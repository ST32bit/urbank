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
    surfaceVariant = Color(0xFFF1F5F9),
    onSurfaceVariant = ForestTextSecondary,
    outline = ForestBorder,
    outlineVariant = Color(0xFFE2E8F0),
    error = ErrorRed,
    onError = Color.White,
    errorContainer = ErrorContainer,
    onErrorContainer = Color(0xFF991B1B),
)

private val DarkColorScheme = darkColorScheme(
    primary = StellarAmber,
    onPrimary = SpaceNavyTop,
    primaryContainer = CosmicViolet.copy(alpha = 0.22f),
    onPrimaryContainer = ChampagneMetallicStart,
    secondary = CosmicViolet,
    onSecondary = TextPrimary,
    secondaryContainer = CosmicControlBg,
    onSecondaryContainer = TextPrimary,
    tertiary = SunsetGlow,
    onTertiary = SpaceNavyTop,
    background = SpaceNavyTop,
    onBackground = TextPrimary,
    surface = CosmicCardSolid,
    onSurface = TextPrimary,
    surfaceVariant = CosmicControlBg,
    onSurfaceVariant = TextSecondary,
    outline = CosmicViolet.copy(alpha = 0.30f),
    outlineVariant = Color.White.copy(alpha = 0.08f),
    error = CosmicCrimsonAlert,
    onError = Color.White,
    errorContainer = Color(0xFF450A0A),
    onErrorContainer = Color(0xFFFCA5A5),
)

@Composable
fun rememberIsDarkTheme(): Boolean {
    val mode = ThemeManager.themeMode.collectAsState().value
    return when (mode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }
}

/**
 * Brand theme for MEbanking — Light Private Wealth Slate & Dark Universe Deep Blue (Amber & Violet).
 */
@Composable
fun MEbankingTheme(
    darkTheme: Boolean = rememberIsDarkTheme(),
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
