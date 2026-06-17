package com.silentdev.employeeprofilemanagement

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.silentdev.employeeprofilemanagement.core_theme.AppTheme
import com.silentdev.employeeprofilemanagement.navigation.EmployeeNavHost

@Composable
@Preview
fun App() {
    AppTheme(darkTheme = true) {
        EmployeeNavHost()
    }
}
