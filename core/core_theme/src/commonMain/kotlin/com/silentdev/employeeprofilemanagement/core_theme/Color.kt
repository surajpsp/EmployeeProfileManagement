package com.silentdev.employeeprofilemanagement.core_theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// Design tokens from ui/colors_and_type.css + screens.css (AstroSwara gold).
private val Gold = Color(0xFFFFC107)        // --accent
private val GoldFg = Color(0xFF191919)      // --accent-fg
private val Orange = Color(0xFFFF6F61)      // errors / danger

internal val LightColors = lightColorScheme(
    primary = Gold,
    onPrimary = GoldFg,
    primaryContainer = Color(0xFFFFF8E7),
    onPrimaryContainer = Color(0xFF8B6000),
    secondary = Orange,
    onSecondary = Color.White,
    tertiary = Color(0xFFF2930D),
    background = Color(0xFFF4F5F2),   // --app-screen
    onBackground = Color(0xFF15181E), // --app-text
    surface = Color(0xFFFFFFFF),      // --app-card
    onSurface = Color(0xFF15181E),
    surfaceVariant = Color(0xFFF1F2F5), // --app-surface
    onSurfaceVariant = Color(0xFF565D6D), // --app-text-2
    outline = Color(0xFFE7E9ED),      // --app-border
    error = Orange,
    onError = Color.White,
)

internal val DarkColors = darkColorScheme(
    primary = Gold,
    onPrimary = GoldFg,
    primaryContainer = Color(0xFF2A2410),
    onPrimaryContainer = Gold,
    secondary = Orange,
    onSecondary = Color.White,
    tertiary = Color(0xFFF2930D),
    background = Color(0xFF0E0F12),   // --app-screen (dark)
    onBackground = Color(0xFFF3F4F7), // --app-text
    surface = Color(0xFF181A1F),      // --app-card
    onSurface = Color(0xFFF3F4F7),
    surfaceVariant = Color(0xFF23262D), // --app-surface
    onSurfaceVariant = Color(0xFFA2A8B4), // --app-text-2
    outline = Color(0xFF2A2E37),      // --app-border
    error = Orange,
    onError = Color.White,
)
