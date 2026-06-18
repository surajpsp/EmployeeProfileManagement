package com.silentdev.employeeprofilemanagement.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.savedstate.read
import com.silentdev.employeeprofilemanagement.HomeScreen
import com.silentdev.employeeprofilemanagement.feature.employeedetail.presentation.EmployeeDetailScreen
import com.silentdev.employeeprofilemanagement.feature.employeeform.presentation.form.EmployeeFormScreen
import com.silentdev.employeeprofilemanagement.feature.recentlyviewed.presentation.RecentlyViewedScreen

@Composable
fun EmployeeNavHost() {
    val nav = rememberNavController()
    NavHost(navController = nav, startDestination = Screen.EmployeeList.route) {
        composable(Screen.EmployeeList.route) {
            HomeScreen(
                onAdd = { nav.navigate(Screen.AddEmployee.route) },
                onOpenDetail = { id -> nav.navigate(Screen.EmployeeDetail.createRoute(id)) },
            )
        }
        composable(Screen.AddEmployee.route) {
            EmployeeFormScreen(onNavigateBack = { nav.popBackStack() })
        }
        composable(
            Screen.EditEmployee.route,
            arguments = listOf(navArgument("id") { type = NavType.StringType }),
        ) { entry ->
            val id = entry.arguments?.read { getStringOrNull("id") }
            EmployeeFormScreen(onNavigateBack = { nav.popBackStack() }, employeeId = id)
        }
        composable(
            Screen.EmployeeDetail.route,
            arguments = listOf(navArgument("id") { type = NavType.StringType }),
        ) { entry ->
            val id = entry.arguments?.read { getStringOrNull("id") }.orEmpty()
            EmployeeDetailScreen(
                employeeId = id,
                onNavigateBack = { nav.popBackStack() },
                onEdit = { eid -> nav.navigate(Screen.EditEmployee.createRoute(eid)) },
            )
        }
        composable(Screen.RecentlyViewed.route) {
            RecentlyViewedScreen(
                onNavigateBack = { nav.popBackStack() },
                onOpenDetail = { id -> nav.navigate(Screen.EmployeeDetail.createRoute(id)) },
            )
        }
    }
}
