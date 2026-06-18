package com.silentdev.employeeprofilemanagement.core_theme

import androidx.compose.runtime.Composable

/**
 * Keeps the OS status bar + navigation bar icon contrast in sync with the theme:
 * light theme → dark icons, dark theme → light icons.
 */
@Composable
expect fun SystemBarsEffect(darkTheme: Boolean)
