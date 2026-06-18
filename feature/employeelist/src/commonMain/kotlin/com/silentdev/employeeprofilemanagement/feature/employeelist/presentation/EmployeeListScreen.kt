package com.silentdev.employeeprofilemanagement.feature.employeelist.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.silentdev.employeeprofilemanagement.core_theme.AppThemeState
import com.silentdev.employeeprofilemanagement.core_utils.initials
import com.silentdev.employeeprofilemanagement.feature.employeelist.domain.model.Employee
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmployeeListScreen(
    onAdd: () -> Unit,
    onOpenDetail: (String) -> Unit,
    viewModel: EmployeeListViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val query by viewModel.liveQuery.collectAsStateWithLifecycle()
    val colors = MaterialTheme.colorScheme

    Scaffold(
        containerColor = colors.background,
        topBar = {
            TopAppBar(
                title = { Text("Roster", fontWeight = FontWeight.Bold) },
                actions = {
                    Text(
                        if (AppThemeState.isDark) "☀️" else "🌙",
                        fontSize = 20.sp,
                        modifier = Modifier.padding(end = 16.dp).clickable { AppThemeState.toggle() },
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = colors.background, titleContentColor = colors.onSurface),
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAdd, containerColor = colors.primary, contentColor = colors.onPrimary) {
                Text("+", fontSize = 26.sp)
            }
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 18.dp)) {
            OutlinedTextField(
                value = query, onValueChange = viewModel::onQuery,
                modifier = Modifier.fillMaxWidth(), singleLine = true,
                placeholder = { Text("Search name or email") }, shape = RoundedCornerShape(14.dp),
            )
            if (state.employees.isEmpty() && !state.loading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No employees yet — tap + to add", color = colors.onSurfaceVariant)
                }
            } else {
                LazyColumn(
                    Modifier.fillMaxSize().padding(top = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(state.employees, key = { it.id }) { e ->
                        EmployeeRow(e, onClick = { onOpenDetail(e.id) })
                    }
                }
            }
        }
    }
}

@Composable
private fun EmployeeRow(e: Employee, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(colors.surface)
            .clickable { onClick() }.padding(14.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(Modifier.size(44.dp).clip(CircleShape).background(Color(e.department.colorHex)), contentAlignment = Alignment.Center) {
            Text(e.fullName.initials(), color = Color.White, fontWeight = FontWeight.Bold)
        }
        Column(Modifier.weight(1f)) {
            Text(e.fullName, fontWeight = FontWeight.SemiBold, color = colors.onSurface)
            Text("${e.department.label} · ${e.employmentType.label}", fontSize = 12.sp, color = colors.onSurfaceVariant)
        }
        if (!e.isActive) Text("Inactive", fontSize = 11.sp, color = colors.error)
    }
}
