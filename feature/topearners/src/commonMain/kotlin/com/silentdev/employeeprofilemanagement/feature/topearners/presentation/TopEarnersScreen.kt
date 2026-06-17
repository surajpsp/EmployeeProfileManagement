package com.silentdev.employeeprofilemanagement.feature.topearners.presentation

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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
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
import com.silentdev.employeeprofilemanagement.core_utils.initials
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopEarnersScreen(
    onNavigateBack: () -> Unit,
    viewModel: TopEarnersViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val colors = MaterialTheme.colorScheme

    Scaffold(
        containerColor = colors.background,
        topBar = {
            TopAppBar(
                title = { Text("Top Earners", fontWeight = FontWeight.SemiBold) },
                navigationIcon = { IconButton(onClick = onNavigateBack) { Text("‹", fontSize = 30.sp, color = colors.onSurface) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = colors.background, titleContentColor = colors.onSurface),
            )
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(18.dp)) {
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(colors.surface).padding(14.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("Show top N", color = colors.onSurface, fontWeight = FontWeight.SemiBold)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Stepper("–", viewModel::decrement)
                    Text("${state.n}", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = colors.onSurface)
                    Stepper("+", viewModel::increment)
                }
            }
            LazyColumn(Modifier.fillMaxSize().padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                itemsIndexed(state.earners, key = { _, e -> e.id }) { i, e ->
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(colors.surface).padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text("#${i + 1}", fontWeight = FontWeight.Bold, color = colors.primary)
                        Box(Modifier.size(40.dp).clip(CircleShape).background(Color(e.department.colorHex)), contentAlignment = Alignment.Center) {
                            Text(e.fullName.initials(), color = Color.White, fontWeight = FontWeight.Bold)
                        }
                        Column(Modifier.weight(1f)) {
                            Text(e.fullName, fontWeight = FontWeight.SemiBold, color = colors.onSurface)
                            Text(e.department.label, fontSize = 12.sp, color = colors.onSurfaceVariant)
                        }
                        Text("₹${e.salary.toLong()}", fontWeight = FontWeight.Bold, color = colors.onSurface)
                    }
                }
            }
        }
    }
}

@Composable
private fun Stepper(symbol: String, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Box(
        Modifier.size(34.dp).clip(CircleShape).background(colors.primary.copy(alpha = 0.16f)).clickable { onClick() },
        contentAlignment = Alignment.Center,
    ) { Text(symbol, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = colors.primary) }
}
