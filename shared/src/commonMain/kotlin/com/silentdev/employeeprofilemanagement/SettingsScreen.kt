package com.silentdev.employeeprofilemanagement

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.silentdev.employeeprofilemanagement.core_resource.generated.resources.Res
import com.silentdev.employeeprofilemanagement.core_resource.generated.resources.ic_chart
import com.silentdev.employeeprofilemanagement.core_resource.generated.resources.ic_chevron_right
import com.silentdev.employeeprofilemanagement.core_resource.generated.resources.ic_clock
import com.silentdev.employeeprofilemanagement.core_resource.generated.resources.ic_minus
import com.silentdev.employeeprofilemanagement.core_resource.generated.resources.ic_moon
import com.silentdev.employeeprofilemanagement.core_resource.generated.resources.ic_plus
import com.silentdev.employeeprofilemanagement.core_resource.generated.resources.ic_share
import com.silentdev.employeeprofilemanagement.core_resource.generated.resources.ic_sun
import com.silentdev.employeeprofilemanagement.core_resource.generated.resources.ic_trash
import com.silentdev.employeeprofilemanagement.core_resource.generated.resources.ic_trophy
import com.silentdev.employeeprofilemanagement.core_resource.outfitFamily
import com.silentdev.employeeprofilemanagement.core_resource.robotoFamily
import com.silentdev.employeeprofilemanagement.core_theme.AppThemeState
import com.silentdev.employeeprofilemanagement.core_theme.Currency
import com.silentdev.employeeprofilemanagement.core_theme.CurrencyState
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.viewmodel.koinViewModel

private val Danger = Color(0xFFFF6F61)

@Composable
fun SettingsScreen(viewModel: SettingsViewModel = koinViewModel()) {
    val colors = MaterialTheme.colorScheme
    val outfit = outfitFamily()
    val roboto = robotoFamily()
    val text3 = colors.onSurfaceVariant.copy(alpha = 0.65f)

    var topN by remember { mutableStateOf(5) }
    val employees by viewModel.employees.collectAsStateWithLifecycle()
    val exportPdf = rememberPdfExporter()
    var showCurrency by remember { mutableStateOf(false) }
    var showClearConfirm by remember { mutableStateOf(false) }

    if (showCurrency) {
        CurrencyDialog(current = CurrencyState.current, onPick = { viewModel.setCurrency(it); showCurrency = false }, onDismiss = { showCurrency = false })
    }
    if (showClearConfirm) {
        ClearDataDialog(
            count = employees.size,
            onConfirm = { viewModel.clearAll(); showClearConfirm = false },
            onCancel = { showClearConfirm = false },
        )
    }

    Column(
        Modifier.fillMaxSize().background(colors.background)
            .verticalScroll(rememberScrollState())
            .padding(bottom = 16.dp),
    ) {
        // Header
        Text(
            "Settings",
            fontFamily = outfit, fontWeight = FontWeight.Bold, fontSize = 26.sp, color = colors.onSurface,
            modifier = Modifier.padding(start = 18.dp, end = 18.dp, top = 10.dp, bottom = 10.dp),
        )

        // ---- Appearance ----
        SectionLabel("APPEARANCE", text3)
        SettingsCard {
            SettingRow(
                icon = Res.drawable.ic_moon, label = "Dark mode", sub = "Persisted via DataStore",
                roboto = roboto, text3 = text3,
                right = { ToggleSwitch(on = AppThemeState.isDark) { AppThemeState.toggle() } },
            )
            RowDivider(colors.outline)
            SettingRow(
                icon = Res.drawable.ic_sun, label = "Theme", sub = "Follow system",
                roboto = roboto, text3 = text3,
                right = { ChevronRight(text3) },
            )
        }

        // ---- Data & Algorithms ----
        SectionLabel("DATA & ALGORITHMS", text3)
        SettingsCard {
            SettingRow(
                icon = Res.drawable.ic_trophy, label = "Top earners count", sub = "Default N for min-heap",
                roboto = roboto, text3 = text3,
                right = { Stepper(value = topN, outfit = outfit, onMinus = { if (topN > 1) topN-- }, onPlus = { if (topN < 20) topN++ }) },
            )
            RowDivider(colors.outline)
            SettingRow(
                icon = Res.drawable.ic_chart, label = "Currency", sub = "Salary display",
                roboto = roboto, text3 = text3, onClick = { showCurrency = true },
                right = {
                    Text("${CurrencyState.symbol} ${CurrencyState.current.code}", fontFamily = roboto, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = colors.onSurfaceVariant)
                },
            )
            RowDivider(colors.outline)
            SettingRow(
                icon = Res.drawable.ic_clock, label = "Recently viewed limit", sub = null,
                roboto = roboto, text3 = text3,
                right = {
                    Text("10", fontFamily = outfit, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = colors.onSurfaceVariant)
                },
            )
        }

        // ---- Data ----
        SectionLabel("DATA", text3)
        SettingsCard {
            SettingRow(
                icon = Res.drawable.ic_share, label = "Export employees", sub = "Share as PDF",
                roboto = roboto, text3 = text3,
                onClick = { if (employees.isNotEmpty()) exportPdf(employees) },
                right = { ChevronRight(text3) },
            )
            RowDivider(colors.outline)
            SettingRow(
                icon = Res.drawable.ic_trash, label = "Clear all data", sub = "Wipe local database",
                roboto = roboto, text3 = text3, danger = true,
                onClick = { showClearConfirm = true },
                right = { ChevronRight(Danger) },
            )
        }

        Spacer(Modifier.height(8.dp))
        Text(
            "Roster v1.0.0 · build 4 · KMP",
            fontFamily = roboto, fontSize = 11.5.sp, color = text3,
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
    }
}

@Composable
private fun SectionLabel(text: String, text3: Color) {
    Text(
        text,
        fontFamily = robotoFamily(), fontWeight = FontWeight.Bold, fontSize = 11.sp,
        letterSpacing = 0.8.sp, color = text3,
        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 8.dp),
    )
}

@Composable
private fun SettingsCard(content: @Composable () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(colors.surface)
            .border(1.dp, colors.outline, RoundedCornerShape(18.dp)),
    ) { content() }
}

@Composable
private fun RowDivider(outline: Color) {
    Box(Modifier.fillMaxWidth().padding(start = 65.dp).height(1.dp).background(outline.copy(alpha = 0.7f)))
}

@Composable
private fun SettingRow(
    icon: DrawableResource,
    label: String,
    sub: String?,
    roboto: androidx.compose.ui.text.font.FontFamily,
    text3: Color,
    danger: Boolean = false,
    onClick: (() -> Unit)? = null,
    right: @Composable () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val labelColor = if (danger) Danger else colors.onSurface
    val iconTileBg = if (danger) Danger.copy(alpha = 0.13f) else colors.surfaceVariant
    val iconTint = if (danger) Danger else colors.onSurfaceVariant
    Row(
        Modifier.fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
            .padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(13.dp),
    ) {
        Box(
            Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(iconTileBg),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painterResource(icon), null,
                Modifier.size(18.dp), colorFilter = ColorFilter.tint(iconTint),
            )
        }
        Column(Modifier.weight(1f)) {
            Text(label, fontFamily = roboto, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = labelColor)
            if (sub != null) {
                Text(sub, fontFamily = roboto, fontSize = 11.5.sp, color = text3, modifier = Modifier.padding(top = 2.dp))
            }
        }
        right()
    }
}

@Composable
private fun ChevronRight(tint: Color) {
    Image(
        painterResource(Res.drawable.ic_chevron_right), null,
        Modifier.size(18.dp), colorFilter = ColorFilter.tint(tint),
    )
}

@Composable
private fun ToggleSwitch(on: Boolean, onToggle: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Box(
        Modifier.width(46.dp).height(28.dp).clip(CircleShape)
            .background(if (on) colors.primary else colors.outline)
            .clickable { onToggle() }
            .padding(3.dp),
        contentAlignment = if (on) Alignment.CenterEnd else Alignment.CenterStart,
    ) {
        Box(Modifier.size(22.dp).clip(CircleShape).background(Color.White))
    }
}

@Composable
private fun Stepper(
    value: Int,
    outfit: androidx.compose.ui.text.font.FontFamily,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(
            Modifier.size(28.dp).clip(RoundedCornerShape(8.dp)).background(colors.surfaceVariant)
                .clickable { onMinus() },
            contentAlignment = Alignment.Center,
        ) {
            Image(painterResource(Res.drawable.ic_minus), null, Modifier.size(15.dp), colorFilter = ColorFilter.tint(colors.onSurface))
        }
        Text(value.toString(), fontFamily = outfit, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = colors.onSurface, modifier = Modifier.width(14.dp), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        Box(
            Modifier.size(28.dp).clip(RoundedCornerShape(8.dp)).background(colors.primary)
                .clickable { onPlus() },
            contentAlignment = Alignment.Center,
        ) {
            Image(painterResource(Res.drawable.ic_plus), null, Modifier.size(15.dp), colorFilter = ColorFilter.tint(colors.onPrimary))
        }
    }
}

@Composable
private fun CurrencyDialog(current: Currency, onPick: (Currency) -> Unit, onDismiss: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(
            Modifier.fillMaxWidth(0.86f).clip(RoundedCornerShape(22.dp)).background(colors.surface).padding(vertical = 18.dp),
        ) {
            Text("Display currency", fontFamily = outfitFamily(), fontWeight = FontWeight.Bold, fontSize = 18.sp,
                color = colors.onSurface, modifier = Modifier.padding(start = 18.dp, end = 18.dp, bottom = 10.dp))
            Currency.entries.forEach { c ->
                val on = c == current
                Row(
                    Modifier.fillMaxWidth()
                        .background(if (on) colors.primary.copy(alpha = 0.16f) else Color.Transparent)
                        .clickable { onPick(c) }.padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("${c.symbol}  ${c.code}", fontFamily = robotoFamily(),
                        fontWeight = if (on) FontWeight.Bold else FontWeight.Medium, fontSize = 15.sp,
                        color = colors.onSurface, modifier = Modifier.weight(1f))
                    if (on) Box(Modifier.size(10.dp).clip(CircleShape).background(colors.primary))
                }
            }
        }
    }
}

@Composable
private fun ClearDataDialog(count: Int, onConfirm: () -> Unit, onCancel: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Dialog(onDismissRequest = onCancel) {
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(colors.surface).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(Modifier.size(60.dp).clip(CircleShape).background(Danger.copy(alpha = 0.14f)), contentAlignment = Alignment.Center) {
                Image(painterResource(Res.drawable.ic_trash), null, Modifier.size(26.dp), colorFilter = ColorFilter.tint(Danger))
            }
            Text("Clear all data?", fontFamily = outfitFamily(), fontWeight = FontWeight.Bold, fontSize = 19.sp,
                color = colors.onSurface, modifier = Modifier.padding(top = 16.dp))
            Text(
                "This permanently removes all $count employees from this device. The default sample employees return when you reopen the app.",
                fontFamily = robotoFamily(), fontSize = 13.5.sp, color = colors.onSurfaceVariant,
                textAlign = TextAlign.Center, lineHeight = 20.sp, modifier = Modifier.padding(top = 8.dp, bottom = 22.dp),
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                Box(
                    Modifier.weight(1f).height(48.dp).clip(RoundedCornerShape(28.dp))
                        .border(1.5.dp, colors.outline, RoundedCornerShape(28.dp)).clickable { onCancel() },
                    contentAlignment = Alignment.Center,
                ) { Text("Cancel", fontFamily = outfitFamily(), fontWeight = FontWeight.Bold, fontSize = 15.sp, color = colors.onSurface) }
                Box(
                    Modifier.weight(1f).height(48.dp).clip(RoundedCornerShape(28.dp)).background(Danger).clickable { onConfirm() },
                    contentAlignment = Alignment.Center,
                ) { Text("Clear", fontFamily = outfitFamily(), fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.White) }
            }
        }
    }
}
