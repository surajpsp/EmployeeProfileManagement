package com.silentdev.employeeprofilemanagement.feature.employeedetail.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.silentdev.employeeprofilemanagement.core_utils.initials
import com.silentdev.employeeprofilemanagement.feature.employeedetail.domain.model.Employee
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmployeeDetailScreen(
    employeeId: String,
    onNavigateBack: () -> Unit,
    onEdit: (String) -> Unit,
    viewModel: EmployeeDetailViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val colors = MaterialTheme.colorScheme
    LaunchedEffect(employeeId) { viewModel.load(employeeId) }

    Scaffold(
        containerColor = colors.background,
        topBar = {
            TopAppBar(
                title = { Text("Profile", fontWeight = FontWeight.SemiBold) },
                navigationIcon = { IconButton(onClick = onNavigateBack) { Text("‹", fontSize = 30.sp, color = colors.onSurface) } },
                actions = {
                    if (state is DetailUiState.Success) {
                        Text("Edit", color = colors.primary, fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(end = 16.dp).clickable { onEdit(employeeId) })
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = colors.background, titleContentColor = colors.onSurface),
            )
        },
    ) { padding ->
        when (val s = state) {
            is DetailUiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            is DetailUiState.Error -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text(s.message, color = colors.error) }
            is DetailUiState.Success -> DetailContent(s.employee, Modifier.padding(padding))
        }
    }
}

@Composable
private fun DetailContent(e: Employee, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(Modifier.size(96.dp).clip(CircleShape).background(Color(e.department.colorHex)), contentAlignment = Alignment.Center) {
            Text(e.fullName.initials(), color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.Bold)
        }
        Text(e.fullName, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = colors.onSurface)
        Text("${e.department.label} · ${e.employmentType.label}", color = colors.onSurfaceVariant)
        Column(Modifier.fillMaxWidth().padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            DetailRow("Email", e.email)
            DetailRow("Phone", e.phone)
            DetailRow("Address", e.address)
            DetailRow("Gender", e.gender.label)
            DetailRow("Skills", e.skills.joinToString { it.label }.ifBlank { "—" })
            DetailRow("Joining date", e.joiningDate.toString())
            DetailRow("Salary", "₹${e.salary.toLong()}")
            DetailRow("Status", if (e.isActive) "Active" else "Inactive")
            e.resumeName?.let { DetailRow("Resume", it) }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    val colors = MaterialTheme.colorScheme
    Column {
        Text(label, fontSize = 11.5.sp, color = colors.onSurfaceVariant, fontWeight = FontWeight.SemiBold)
        Text(value, fontSize = 15.sp, color = colors.onSurface)
    }
}
