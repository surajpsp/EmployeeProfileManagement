package com.silentdev.employeeprofilemanagement.feature.deptsummary.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.silentdev.employeeprofilemanagement.core_resource.generated.resources.Res
import com.silentdev.employeeprofilemanagement.core_resource.generated.resources.ic_back
import com.silentdev.employeeprofilemanagement.core_resource.generated.resources.ic_share
import com.silentdev.employeeprofilemanagement.core_resource.outfitFamily
import com.silentdev.employeeprofilemanagement.core_resource.robotoFamily
import com.silentdev.employeeprofilemanagement.feature.deptsummary.domain.usecase.DeptStat
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.viewmodel.koinViewModel

private val Online = Color(0xFF22C55E)

@Composable
fun DeptSummaryScreen(
    onNavigateBack: () -> Unit,
    viewModel: DeptSummaryViewModel = koinViewModel(),
) {
    val stats by viewModel.state.collectAsStateWithLifecycle()
    val colors = MaterialTheme.colorScheme
    val outfit = outfitFamily()
    val roboto = robotoFamily()
    val text3 = colors.onSurfaceVariant.copy(alpha = 0.65f)
    val people = stats.sumOf { it.headcount }
    val maxCount = (stats.maxOfOrNull { it.headcount } ?: 1).coerceAtLeast(1)

    Column(Modifier.fillMaxSize().background(colors.background)) {
        // ---- Top bar ----
        Row(
            Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier.size(40.dp).shadow(1.dp, RoundedCornerShape(12.dp)).clip(RoundedCornerShape(12.dp))
                    .background(colors.surface).clickable { onNavigateBack() },
                contentAlignment = Alignment.Center,
            ) {
                Image(painterResource(Res.drawable.ic_back), null, Modifier.size(20.dp), colorFilter = ColorFilter.tint(colors.onSurface))
            }
            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                Text("Departments", fontFamily = outfit, fontWeight = FontWeight.Bold, fontSize = 24.sp, color = colors.onSurface)
                Text("${stats.size} departments · $people people", fontFamily = roboto, fontSize = 12.sp, color = text3, modifier = Modifier.padding(top = 2.dp))
            }
            Box(
                Modifier.size(40.dp).shadow(1.dp, RoundedCornerShape(12.dp)).clip(RoundedCornerShape(12.dp))
                    .background(colors.surface),
                contentAlignment = Alignment.Center,
            ) {
                Image(painterResource(Res.drawable.ic_share), null, Modifier.size(18.dp), colorFilter = ColorFilter.tint(colors.onSurface))
            }
        }

        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp)) {
            // ---- Chart card ----
            Column(
                Modifier.fillMaxWidth().shadow(1.dp, RoundedCornerShape(16.dp)).clip(RoundedCornerShape(16.dp))
                    .background(colors.surface).padding(start = 16.dp, end = 16.dp, top = 18.dp, bottom = 14.dp),
            ) {
                Text(
                    "HEADCOUNT PER DEPARTMENT",
                    fontFamily = roboto, fontWeight = FontWeight.Bold, fontSize = 10.5.sp,
                    color = text3, letterSpacing = 0.6.sp, modifier = Modifier.padding(bottom = 16.dp),
                )
                Row(
                    Modifier.fillMaxWidth().height(150.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Bottom,
                ) {
                    stats.forEach { s ->
                        val c = Color(s.department.colorHex)
                        Column(
                            Modifier.weight(1f).fillMaxHeight(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Bottom,
                        ) {
                            Text("${s.headcount}", fontFamily = outfit, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = c)
                            Spacer(Modifier.height(8.dp))
                            Box(
                                Modifier.width(30.dp)
                                    .height((s.headcount.toFloat() / maxCount * 108).dp)
                                    .clip(RoundedCornerShape(topStart = 7.dp, topEnd = 7.dp, bottomStart = 3.dp, bottomEnd = 3.dp))
                                    .background(Brush.verticalGradient(listOf(c, c.copy(alpha = 0.55f)))),
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                s.department.label.take(4),
                                fontFamily = roboto, fontWeight = FontWeight.Bold, fontSize = 9.5.sp,
                                color = colors.onSurfaceVariant, maxLines = 1,
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // ---- Table card ----
            Column(
                Modifier.fillMaxWidth().shadow(1.dp, RoundedCornerShape(16.dp)).clip(RoundedCornerShape(16.dp))
                    .background(colors.surface),
            ) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 11.dp)) {
                    Th("DEPARTMENT", Modifier.weight(1.6f), TextAlign.Start, roboto, text3)
                    Th("TOTAL", Modifier.weight(0.7f), TextAlign.Center, roboto, text3)
                    Th("ACTIVE", Modifier.weight(0.7f), TextAlign.Center, roboto, text3)
                    Th("AVG PAY", Modifier.weight(1.1f), TextAlign.End, roboto, text3)
                }
                stats.forEachIndexed { i, s ->
                    if (i == 0) HorizontalDivider(color = colors.outline)
                    DeptRow(s, outfit, roboto)
                    if (i < stats.lastIndex) HorizontalDivider(color = colors.outline)
                }
            }

            Spacer(Modifier.height(14.dp))
            Text(
                "Tap a row to filter the list by department",
                fontFamily = roboto, fontSize = 11.sp, color = text3,
                modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun Th(label: String, modifier: Modifier, align: TextAlign, roboto: androidx.compose.ui.text.font.FontFamily, color: Color) {
    Text(label, modifier = modifier, fontFamily = roboto, fontWeight = FontWeight.Bold, fontSize = 10.sp, color = color, letterSpacing = 0.4.sp, textAlign = align)
}

@Composable
private fun DeptRow(s: DeptStat, outfit: androidx.compose.ui.text.font.FontFamily, roboto: androidx.compose.ui.text.font.FontFamily) {
    val colors = MaterialTheme.colorScheme
    val c = Color(s.department.colorHex)
    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Row(Modifier.weight(1.6f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(Modifier.size(8.dp).clip(RoundedCornerShape(2.dp)).background(c))
            Text(s.department.label, fontFamily = roboto, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = colors.onSurface, maxLines = 1)
        }
        Text("${s.headcount}", Modifier.weight(0.7f), fontFamily = outfit, fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = colors.onSurface, textAlign = TextAlign.Center)
        Text("${s.activeCount}", Modifier.weight(0.7f), fontFamily = outfit, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = Online, textAlign = TextAlign.Center)
        Text(shortINR(s.avgSalary), Modifier.weight(1.1f), fontFamily = outfit, fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp, color = colors.onSurfaceVariant, textAlign = TextAlign.End)
    }
}

/** Short Indian-rupee amount: 34L, 29.5L, 1.2 Cr. */
private fun shortINR(n: Double): String = when {
    n >= 10_000_000 -> "₹" + trimZeros(n / 10_000_000, 2) + " Cr"
    n >= 100_000 -> "₹" + trimZeros(n / 100_000, 1) + "L"
    else -> "₹" + n.toLong().toString()
}

private fun trimZeros(value: Double, decimals: Int): String {
    val factor = if (decimals == 2) 100.0 else 10.0
    val rounded = kotlin.math.round(value * factor) / factor
    return if (rounded == rounded.toLong().toDouble()) rounded.toLong().toString()
    else rounded.toString().trimEnd('0').trimEnd('.')
}
