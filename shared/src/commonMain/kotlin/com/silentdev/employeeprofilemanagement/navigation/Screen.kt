package com.silentdev.employeeprofilemanagement.navigation

/** Type-safe route registry for the app. One destination per feature module. */
sealed class Screen(val route: String) {
    data object EmployeeList : Screen("employee_list")
    data object AddEmployee : Screen("employee_form")
    data object EditEmployee : Screen("employee_form/{id}") {
        fun createRoute(id: String) = "employee_form/$id"
    }
    data object EmployeeDetail : Screen("employee_detail/{id}") {
        fun createRoute(id: String) = "employee_detail/$id"
    }
    data object TopEarners : Screen("top_earners")
    data object DeptSummary : Screen("dept_summary")
    data object RecentlyViewed : Screen("recently_viewed")
}
