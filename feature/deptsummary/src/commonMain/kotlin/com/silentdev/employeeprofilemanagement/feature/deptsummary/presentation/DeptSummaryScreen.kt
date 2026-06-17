package com.silentdev.employeeprofilemanagement.feature.deptsummary.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import com.silentdev.employeeprofilemanagement.feature.deptsummary.domain.usecase.DeptStat
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeptSummaryScreen(
    onNavigateBack: () -> Unit,
    viewModel: DeptSummaryViewModel = koinViewModel(),
) {
    val stats by viewModel.state.collectAsStateWithLifecycle()
    val colors = MaterialTheme.colorScheme
    val maxCount = (stats.maxOfOrNull { it.headcount } ?: 1).coerceAtLeast(1)

    Scaffold(
        containerColor = colors.background,
        topBar = {
            TopAppBar(
                title = { Text("Department Summary", fontWeight = FontWeight.SemiBold) },
                navigationIcon = { IconButton(onClick = onNavigateBack) { Text("‹", fontSize = 30.sp, color = colors.onSurface) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = colors.background, titleContentColor = colors.onSurface),
            )
        },
    ) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding).padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(stats, key = { it.department.name }) { s -> DeptCard(s, maxCount) }
        }
    }
}

@Composable
private fun DeptCard(s: DeptStat, maxCount: Int) {
    val colors = MaterialTheme.colorScheme
    val deptColor = Color(s.department.colorHex)
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(colors.surface).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(s.department.label, fontWeight = FontWeight.SemiBold, color = colors.onSurface)
            Text("${s.headcount} · ${s.activeCount} active", fontSize = 12.sp, color = colors.onSurfaceVariant)
        }
        // simple headcount bar
        Box(Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)).background(colors.surfaceVariant)) {
            Box(Modifier.fillMaxWidth(s.headcount.toFloat() / maxCount).height(8.dp).clip(RoundedCornerShape(4.dp)).background(deptColor))
        }
        Text("Avg salary ₹${s.avgSalary.toLong()}", fontSize = 12.sp, color = colors.onSurfaceVariant)
    }
}
