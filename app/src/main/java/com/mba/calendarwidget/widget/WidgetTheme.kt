package com.mba.calendarwidget.widget

import androidx.compose.ui.graphics.Color
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey

/** Per-widget Glance state key: one of [ThemeMode.storageValue]. */
val ThemeModeKey = stringPreferencesKey("theme_mode")

/** Legacy v1 key (true = dark). Kept for migration; [ThemeMode.resolve] prefers [ThemeModeKey]. */
val DarkThemeKey = booleanPreferencesKey("dark_theme")

data class WidgetColors(
    val background: Color,
    val primary: Color,
    val secondary: Color,
    val accent: Color,
)

val DarkWidgetColors = WidgetColors(
    background = Color(0xFF1C1C1E),
    primary = Color.White,
    secondary = Color(0xFF98989F),
    accent = Color(0xFFFF453A),
)

val LightWidgetColors = WidgetColors(
    background = Color.White,
    primary = Color.Black,
    secondary = Color(0xFF8A8A8E),
    accent = Color(0xFFFF3B30),
)

// Widgets get no real wallpaper blur on Android; translucent "glass" backgrounds let the
// wallpaper show through, which is as close as the platform allows.
val GlassDarkWidgetColors = WidgetColors(
    background = Color(0x8C000000),
    primary = Color.White,
    secondary = Color(0xCCEBEBF5),
    accent = Color(0xFFFF453A),
)

val GlassLightWidgetColors = WidgetColors(
    background = Color(0xA6FFFFFF),
    primary = Color.Black,
    secondary = Color(0x993C3C43),
    accent = Color(0xFFFF3B30),
)

fun colorsFor(mode: ThemeMode): WidgetColors = when (mode) {
    ThemeMode.DARK -> DarkWidgetColors
    ThemeMode.LIGHT -> LightWidgetColors
    ThemeMode.GLASS_DARK -> GlassDarkWidgetColors
    ThemeMode.GLASS_LIGHT -> GlassLightWidgetColors
}
