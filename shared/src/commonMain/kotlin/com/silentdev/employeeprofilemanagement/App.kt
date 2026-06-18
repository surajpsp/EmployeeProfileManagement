package com.silentdev.employeeprofilemanagement

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import com.silentdev.employeeprofilemanagement.core_theme.AppTheme
import com.silentdev.employeeprofilemanagement.navigation.EmployeeNavHost
import kotlinx.coroutines.delay

@Composable
fun App() {
    AppTheme {
        var showSplash by remember { mutableStateOf(true) }
        // Heavy nav graph (Koin VMs, DB) is mounted only AFTER the splash has
        // drawn, so it does not block the splash's first frame.
        var mountContent by remember { mutableStateOf(false) }

        Box(Modifier.fillMaxSize()) {
            if (mountContent) {
                EmployeeNavHost()
            }
            AnimatedVisibility(
                visible = showSplash,
                enter = EnterTransition.None,
                exit = fadeOut(tween(400)),
            ) {
                SplashScreen()
            }
        }

        LaunchedEffect(Unit) {
            // Wait until the splash has actually rendered its first frame...
            withFrameNanos { }
            // ...then build the real content behind it while the splash is shown,
            mountContent = true
            // ...and keep the splash up for its full duration.
            delay(2200)
            showSplash = false
        }
    }
}
