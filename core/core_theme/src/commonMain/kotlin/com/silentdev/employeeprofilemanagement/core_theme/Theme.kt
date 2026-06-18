package com.silentdev.employeeprofilemanagement.core_theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.silentdev.employeeprofilemanagement.core_resource.rememberAppTypography

private val AppShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
)

/**
 * App theme. Defaults to the global [AppThemeState] toggle (light by default).
 * Also keeps OS status/navigation bars in sync via [SystemBarsEffect].
 */
@Composable
fun AppTheme(
    darkTheme: Boolean = AppThemeState.isDark,
    content: @Composable () -> Unit,
) {
    SystemBarsEffect(darkTheme)
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = rememberAppTypography(),
        shapes = AppShapes,
        content = content,
    )
}
