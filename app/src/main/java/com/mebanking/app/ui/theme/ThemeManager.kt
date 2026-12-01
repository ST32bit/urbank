package com.mebanking.app.ui.theme

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class ThemeMode(val displayName: String, val icon: String) {
    SYSTEM("Theo hệ thống", "🖥️"),
    LIGHT("Giao diện Sáng", "☀️"),
    DARK("Giao diện Tối", "🌙"),
}

object ThemeManager {
    private val _themeMode = MutableStateFlow(ThemeMode.LIGHT)
    val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    fun setThemeMode(mode: ThemeMode) {
        _themeMode.value = mode
    }

    fun toggleTheme(isCurrentlyDark: Boolean) {
        _themeMode.value = if (isCurrentlyDark) ThemeMode.LIGHT else ThemeMode.DARK
    }
}
