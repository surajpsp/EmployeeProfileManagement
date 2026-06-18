package com.silentdev.employeeprofilemanagement

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.silentdev.employeeprofilemanagement.core_resource.generated.resources.Res
import com.silentdev.employeeprofilemanagement.core_resource.generated.resources.ic_chart
import com.silentdev.employeeprofilemanagement.core_resource.generated.resources.ic_settings
import com.silentdev.employeeprofilemanagement.core_resource.generated.resources.ic_trophy
import com.silentdev.employeeprofilemanagement.core_resource.generated.resources.ic_users
import com.silentdev.employeeprofilemanagement.core_resource.robotoFamily
import com.silentdev.employeeprofilemanagement.feature.deptsummary.presentation.DeptSummaryScreen
import com.silentdev.employeeprofilemanagement.feature.employeelist.presentation.EmployeeListScreen
import com.silentdev.employeeprofilemanagement.feature.topearners.presentation.TopEarnersScreen
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

private enum class HomeTab(val label: String, val icon: DrawableResource) {
    Employees("Employees", Res.drawable.ic_users),
    TopEarners("Top Earners", Res.drawable.ic_trophy),
    Departments("Departments", Res.drawable.ic_chart),
    Settings("Settings", Res.drawable.ic_settings),
}

/**
 * Top-level shell: hosts the four primary destinations behind a bottom navigation
 * bar (matching the design). The Employees tab is the redesigned roster.
 */
@Composable
fun HomeScreen(
    onAdd: () -> Unit,
    onOpenDetail: (String) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    var tab by remember { mutableStateOf(HomeTab.Employees) }

    Scaffold(
        containerColor = colors.background,
        bottomBar = { AppBottomNav(tab) { tab = it } },
    ) { inner ->
        Box(Modifier.fillMaxSize().padding(inner)) {
            when (tab) {
                HomeTab.Employees -> EmployeeListScreen(onAdd = onAdd, onOpenDetail = onOpenDetail)
                HomeTab.TopEarners -> TopEarnersScreen(onNavigateBack = { tab = HomeTab.Employees })
                HomeTab.Departments -> DeptSummaryScreen(onNavigateBack = { tab = HomeTab.Employees })
                HomeTab.Settings -> SettingsScreen()
            }
        }
    }
}

@Composable
private fun AppBottomNav(active: HomeTab, onSelect: (HomeTab) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val text3 = colors.onSurfaceVariant.copy(alpha = 0.65f)
    Column(
        Modifier.fillMaxWidth()
            .background(colors.surface)
            .navigationBarsPadding(),
    ) {
        Box(Modifier.fillMaxWidth().height(1.dp).background(colors.outline))
        Row(
            Modifier.fillMaxWidth().height(66.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            HomeTab.entries.forEach { item ->
                val selected = item == active
                val tint = if (selected) colors.primary else text3
                Column(
                    Modifier.weight(1f)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) { onSelect(item) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Image(
                        painterResource(item.icon), null,
                        Modifier.size(23.dp), colorFilter = ColorFilter.tint(tint),
                    )
                    Text(
                        item.label,
                        fontFamily = robotoFamily(), fontWeight = FontWeight.SemiBold,
                        fontSize = 10.sp, color = tint,
                    )
                }
            }
        }
    }
}

