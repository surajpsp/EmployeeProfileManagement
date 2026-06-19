package com.silentdev.employeeprofilemanagement.feature.topearners.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.silentdev.employeeprofilemanagement.core_resource.generated.resources.Res
import com.silentdev.employeeprofilemanagement.core_resource.generated.resources.ic_back
import com.silentdev.employeeprofilemanagement.core_resource.generated.resources.ic_minus
import com.silentdev.employeeprofilemanagement.core_resource.generated.resources.ic_plus
import com.silentdev.employeeprofilemanagement.core_resource.generated.resources.ic_trophy
import com.silentdev.employeeprofilemanagement.core_resource.outfitFamily
import com.silentdev.employeeprofilemanagement.core_resource.robotoFamily
import com.silentdev.employeeprofilemanagement.core_utils.initials
import com.silentdev.employeeprofilemanagement.feature.topearners.domain.model.Employee
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.viewmodel.koinViewModel

private val GoldText = Color(0xFF8B6000)

// gold / silver / bronze medal gradients (mirrors ui/screens_data.jsx Medal)
private val MedalPalette = mapOf(
    1 to listOf(Color(0xFFFFD24A), Color(0xFFF2930D)),
    2 to listOf(Color(0xFFE2E6EC), Color(0xFFAEB6C2)),
    3 to listOf(Color(0xFFF0B27A), Color(0xFFC77B3B)),
)
private val Top3Border = listOf(Color(0xFFF2930D), Color(0xFFAEB6C2), Color(0xFFC77B3B))

@Composable
fun TopEarnersScreen(
    onNavigateBack: () -> Unit,
    viewModel: TopEarnersViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val colors = MaterialTheme.colorScheme
    val outfit = outfitFamily()
    val roboto = robotoFamily()
    val text3 = colors.onSurfaceVariant.copy(alpha = 0.65f)

    Column(Modifier.fillMaxSize().background(colors.background)) {
        // ---- Top bar ----
        Row(
            Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier.size(40.dp).shadow(1.dp, RoundedCornerShape(12.dp)).clip(RoundedCornerShape(12.dp))
                    .background(colors.surface).clickable { onNavigateBack() },
                contentAlignment = Alignment.Center,
            ) {
                Image(painterResource(Res.drawable.ic_back), null, Modifier.size(20.dp), colorFilter = ColorFilter.tint(colors.onSurface))
            }
            Text(
                "Top Earners",
                fontFamily = outfit, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = colors.onSurface,
                modifier = Modifier.weight(1f).padding(start = 12.dp),
            )
        }

        // ---- N stepper ----
        Row(
            Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 14.dp)
                .shadow(1.dp, RoundedCornerShape(16.dp)).clip(RoundedCornerShape(16.dp))
                .background(colors.surface).padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                Text("Showing top ${state.n}", fontFamily = roboto, fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = colors.onSurface)
                Text("Min-heap recomputes live", fontFamily = roboto, fontSize = 11.5.sp, color = text3, modifier = Modifier.padding(top = 2.dp))
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                StepperBtn(Res.drawable.ic_minus, colors.surfaceVariant, colors.onSurface, viewModel::decrement)
                Text("${state.n}", fontFamily = outfit, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = colors.onSurface)
                StepperBtn(Res.drawable.ic_plus, colors.primary, colors.onPrimary, viewModel::increment)
            }
        }

        // ---- Earners list ----
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(11.dp),
        ) {
            itemsIndexed(state.earners, key = { _, e -> e.id }) { i, e ->
                EarnerCard(i, e, outfit, roboto, text3)
            }
            item {
                Text(
                    "Computed from ${state.total} employees · O(N) space",
                    fontFamily = roboto, fontSize = 11.sp, color = text3,
                    modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun EarnerCard(index: Int, e: Employee, outfit: FontFamily, roboto: FontFamily, text3: Color) {
    val colors = MaterialTheme.colorScheme
    val top3 = index < 3
    val deptColor = Color(e.department.colorHex)
    Row(
        Modifier.fillMaxWidth().shadow(1.dp, RoundedCornerShape(16.dp)).clip(RoundedCornerShape(16.dp))
            .background(colors.surface)
            .border(if (top3) 1.5.dp else 1.dp, if (top3) Top3Border[index] else colors.outline, RoundedCornerShape(16.dp))
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(13.dp),
    ) {
        Medal(index + 1)
        Box(Modifier.size(46.dp).clip(CircleShape).background(deptColor), contentAlignment = Alignment.Center) {
            Text(e.fullName.initials(), fontFamily = outfit, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
        Column(Modifier.weight(1f)) {
            Text(e.fullName, fontFamily = outfit, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = colors.onSurface)
            Row(
                Modifier.padding(top = 5.dp).clip(RoundedCornerShape(999.dp)).background(deptColor.copy(alpha = 0.13f))
                    .padding(horizontal = 8.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Box(Modifier.size(6.dp).clip(CircleShape).background(deptColor))
                Text(e.department.label, fontFamily = roboto, fontWeight = FontWeight.Bold, fontSize = 10.5.sp, color = deptColor)
            }
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(shortINR(e.salary), fontFamily = outfit, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = colors.onSurface)
            Text("per year", fontFamily = roboto, fontSize = 10.5.sp, color = text3, modifier = Modifier.padding(top = 2.dp))
        }
    }
}

@Composable
private fun Medal(rank: Int) {
    val colors = MaterialTheme.colorScheme
    val palette = MedalPalette[rank]
    if (palette == null) {
        Box(
            Modifier.size(34.dp).clip(CircleShape).background(colors.surfaceVariant),
            contentAlignment = Alignment.Center,
        ) {
            Text("$rank", fontFamily = outfitFamily(), fontWeight = FontWeight.Bold, fontSize = 14.sp, color = colors.onSurfaceVariant)
        }
    } else {
        Box(
            Modifier.size(34.dp).clip(CircleShape).background(Brush.linearGradient(palette)),
            contentAlignment = Alignment.Center,
        ) {
            Image(painterResource(Res.drawable.ic_trophy), null, Modifier.size(17.dp), colorFilter = ColorFilter.tint(Color.White))
        }
    }
}

@Composable
private fun StepperBtn(icon: DrawableResource, bg: Color, tint: Color, onClick: () -> Unit) {
    Box(
        Modifier.size(36.dp).clip(RoundedCornerShape(11.dp)).background(bg).clickable { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        Image(painterResource(icon), null, Modifier.size(18.dp), colorFilter = ColorFilter.tint(tint))
    }
}

/** Short Indian-grouped amount: 34L, 29.5L, 1.2 Cr (symbol per CurrencyState). */
private fun shortINR(n: Double): String {
    val s = com.silentdev.employeeprofilemanagement.core_theme.CurrencyState.symbol
    return when {
        n >= 10_000_000 -> s + trimZeros(n / 10_000_000, 2) + " Cr"
        n >= 100_000 -> s + trimZeros(n / 100_000, 1) + "L"
        else -> s + n.toLong().toString()
    }
}

private fun trimZeros(value: Double, decimals: Int): String {
    val factor = if (decimals == 2) 100.0 else 10.0
    val rounded = kotlin.math.round(value * factor) / factor
    return if (rounded == rounded.toLong().toDouble()) rounded.toLong().toString()
    else rounded.toString().trimEnd('0').trimEnd('.')
}
