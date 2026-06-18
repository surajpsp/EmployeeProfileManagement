package com.silentdev.employeeprofilemanagement.core_theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** App theme toggle. Default = light. Compose snapshot state, observable in composition. */
object AppThemeState {
    var isDark by mutableStateOf(false)
        private set

    fun toggle() { isDark = !isDark }
    fun set(dark: Boolean) { isDark = dark }
}
