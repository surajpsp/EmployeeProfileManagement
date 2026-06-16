package com.silentdev.employeeprofilemanagement.core_navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.NavHostController
import kotlinx.coroutines.flow.collect

@Composable
fun NavigatorEffect(navigator: Navigator, navController: NavHostController) {
    LaunchedEffect(navigator, navController) {
        navigator.commands.collect { command ->
            when (command) {
                is NavCommand.To -> navController.navigate(command.route) {
                    launchSingleTop = command.launchSingleTop
                    command.popUpToRoute?.let { route ->
                        popUpTo(route) { inclusive = command.inclusive }
                    }
                }

                NavCommand.Back -> navController.popBackStack()
            }
        }
    }
}
