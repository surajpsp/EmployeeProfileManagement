package com.silentdev.employeeprofilemanagement.feature.employeedetail.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.silentdev.employeeprofilemanagement.core_resource.generated.resources.Res
import com.silentdev.employeeprofilemanagement.core_resource.generated.resources.ic_back
import com.silentdev.employeeprofilemanagement.core_resource.generated.resources.ic_briefcase
import com.silentdev.employeeprofilemanagement.core_resource.generated.resources.ic_calendar
import com.silentdev.employeeprofilemanagement.core_resource.generated.resources.ic_chart
import com.silentdev.employeeprofilemanagement.core_resource.generated.resources.ic_chevron_right
import com.silentdev.employeeprofilemanagement.core_resource.generated.resources.ic_file
import com.silentdev.employeeprofilemanagement.core_resource.generated.resources.ic_mail
import com.silentdev.employeeprofilemanagement.core_resource.generated.resources.ic_more
import com.silentdev.employeeprofilemanagement.core_resource.generated.resources.ic_phone
import com.silentdev.employeeprofilemanagement.core_camera.loadProfileImage
import com.silentdev.employeeprofilemanagement.core_resource.outfitFamily
import com.silentdev.employeeprofilemanagement.core_resource.robotoFamily
import com.silentdev.employeeprofilemanagement.core_theme.CurrencyState
import com.silentdev.employeeprofilemanagement.core_utils.initials
import com.silentdev.employeeprofilemanagement.feature.employeedetail.domain.model.Employee
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.viewmodel.koinViewModel

private val Online = Color(0xFF22C55E)
private val Danger = Color(0xFFFF6F61)
private val AvatarPalette = listOf(
    0xFFF2930D, 0xFF6366F1, 0xFFEC4899, 0xFF10B981, 0xFF9B3E20,
    0xFF3B82F6, 0xFF8B5CF6, 0xFFEF4444, 0xFF0EA5E9, 0xFFD97757,
).map { Color(it) }

private fun avatarColor(id: String): Color {
    val seed = id.removePrefix("emp_seed_").toIntOrNull()?.minus(1)
    val idx = seed ?: id.hashCode().mod(AvatarPalette.size)
    return AvatarPalette[idx.mod(AvatarPalette.size)]
}

private val MONTHS = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
private fun fmtDate(d: kotlinx.datetime.LocalDate) =
    "${d.dayOfMonth.toString().padStart(2, '0')} ${MONTHS[d.monthNumber - 1]} ${d.year}"

/** Indian-grouped amount: 3400000 -> ₹34,00,000 (symbol per CurrencyState). */
private fun formatINR(n: Double): String {
    val sym = CurrencyState.symbol
    val s = n.toLong().toString()
    if (s.length <= 3) return "$sym$s"
    val last3 = s.takeLast(3)
    val rest = s.dropLast(3)
    val grouped = rest.reversed().chunked(2).joinToString(",").reversed()
    return "$sym$grouped,$last3"
}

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

    Column(Modifier.fillMaxSize().background(colors.background).statusBarsPadding()) {
        // ---- Top bar ----
        Row(
            Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            BoxIcon(Res.drawable.ic_back, onClick = onNavigateBack)
            Text(
                "Profile", fontFamily = outfitFamily(), fontWeight = FontWeight.Bold,
                fontSize = 19.sp, color = colors.onSurface, modifier = Modifier.weight(1f),
            )
            if (state is DetailUiState.Success) BoxIcon(Res.drawable.ic_more, onClick = { onEdit(employeeId) })
        }

        when (val s = state) {
            is DetailUiState.Loading -> Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator() }
            is DetailUiState.Error -> Box(Modifier.fillMaxSize(), Alignment.Center) { Text(s.message, color = colors.error) }
            is DetailUiState.Success -> DetailContent(s.employee, onEdit)
        }
    }
}

@Composable
private fun DetailContent(e: Employee, onEdit: (String) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val outfit = outfitFamily()
    val roboto = robotoFamily()
    val text3 = colors.onSurfaceVariant.copy(alpha = 0.65f)
    val c = avatarColor(e.id)

    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 96.dp),
        ) {
            // ---- Header ----
            Column(Modifier.fillMaxWidth().padding(vertical = 10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Box {
                    var avatar by remember(e.profileImagePath) { mutableStateOf<ImageBitmap?>(null) }
                    LaunchedEffect(e.profileImagePath) {
                        avatar = e.profileImagePath?.let { loadProfileImage(it) }
                    }
                    Box(
                        Modifier.size(104.dp)
                            .shadow(14.dp, CircleShape, ambientColor = c, spotColor = c)
                            .clip(CircleShape).background(c),
                        contentAlignment = Alignment.Center,
                    ) {
                        val img = avatar
                        if (img != null) {
                            Image(img, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                        } else {
                            Text(e.fullName.initials(), fontFamily = outfit, fontWeight = FontWeight.Bold, fontSize = 38.sp, color = Color.White)
                        }
                    }
                    Box(
                        Modifier.align(Alignment.BottomEnd).size(22.dp).clip(CircleShape)
                            .background(colors.background).padding(3.dp)
                            .clip(CircleShape).background(if (e.isActive) Online else text3),
                    )
                }
                Text(e.fullName, fontFamily = outfit, fontWeight = FontWeight.Bold, fontSize = 23.sp, color = colors.onSurface, modifier = Modifier.padding(top = 14.dp))
                if (e.title.isNotBlank()) {
                    Text(e.title, fontFamily = roboto, fontSize = 13.5.sp, color = colors.onSurfaceVariant, modifier = Modifier.padding(top = 3.dp))
                }
                Row(Modifier.padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DeptBadge(e, roboto)
                    StatusBadge(e.isActive, roboto)
                }
            }

            Spacer(Modifier.height(8.dp))

            // ---- Contact ----
            Card {
                InfoRow(Res.drawable.ic_mail, "Email", e.email, roboto, text3, link = true)
                RowDivider()
                InfoRow(Res.drawable.ic_phone, "Phone", e.phone, roboto, text3, link = true)
            }
            Spacer(Modifier.height(12.dp))

            // ---- Employment ----
            Card {
                InfoRow(Res.drawable.ic_briefcase, "Employment type", e.employmentType.label, roboto, text3)
                RowDivider()
                InfoRow(Res.drawable.ic_calendar, "Joining date", fmtDate(e.joiningDate), roboto, text3)
                RowDivider()
                InfoRow(Res.drawable.ic_chart, "Annual salary", formatINR(e.salary), roboto, text3)
            }
            Spacer(Modifier.height(12.dp))

            // ---- Address + skills ----
            Card(pad = 16.dp) {
                SecLabel("ADDRESS", text3)
                Text(e.address, fontFamily = roboto, fontSize = 13.5.sp, color = colors.onSurface, lineHeight = 20.sp, modifier = Modifier.padding(top = 8.dp, bottom = 14.dp))
                SecLabel("SKILLS", text3)
                SkillChips(e, roboto)
            }

            // ---- Document ----
            if (!e.resumeName.isNullOrBlank()) {
                Spacer(Modifier.height(12.dp))
                Card(pad = 14.dp) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(Modifier.size(42.dp).clip(RoundedCornerShape(11.dp)).background(Danger.copy(alpha = 0.14f)), contentAlignment = Alignment.Center) {
                            Image(painterResource(Res.drawable.ic_file), null, Modifier.size(20.dp), colorFilter = ColorFilter.tint(Danger))
                        }
                        Column(Modifier.weight(1f)) {
                            Text(e.resumeName!!, fontFamily = roboto, fontWeight = FontWeight.SemiBold, fontSize = 13.5.sp, color = colors.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("PDF" + (e.resumeSize?.let { " · ${it / 1024 / 1024f} MB".take(9) } ?: ""), fontFamily = roboto, fontSize = 11.5.sp, color = text3)
                        }
                        Text("Open", fontFamily = roboto, fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = colors.onSurface,
                            modifier = Modifier.clip(RoundedCornerShape(999.dp)).background(colors.primary.copy(alpha = 0.16f)).padding(horizontal = 14.dp, vertical = 8.dp))
                    }
                }
            }
        }

        // ---- Edit FAB ----
        Box(
            Modifier.align(Alignment.BottomEnd).padding(end = 18.dp, bottom = 26.dp).size(58.dp)
                .shadow(10.dp, RoundedCornerShape(20.dp)).clip(RoundedCornerShape(20.dp))
                .background(colors.primary).clickable { onEdit(e.id) },
            contentAlignment = Alignment.Center,
        ) {
            Text("✎", fontSize = 22.sp, color = colors.onPrimary)
        }
    }
}

@Composable
private fun BoxIcon(icon: DrawableResource, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Box(
        Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)).background(colors.surface)
            .border(1.dp, colors.outline, RoundedCornerShape(12.dp)).clickable { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        Image(painterResource(icon), null, Modifier.size(20.dp), colorFilter = ColorFilter.tint(colors.onSurface))
    }
}

@Composable
private fun Card(pad: Dp = 0.dp, content: @Composable () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column(
        Modifier.fillMaxWidth().shadow(1.dp, RoundedCornerShape(18.dp)).clip(RoundedCornerShape(18.dp))
            .background(colors.surface).border(1.dp, colors.outline, RoundedCornerShape(18.dp))
            .padding(if (pad == 0.dp) 0.dp else pad),
    ) {
        if (pad == 0.dp) Box(Modifier.padding(horizontal = 16.dp)) { Column { content() } } else content()
    }
}

@Composable
private fun InfoRow(icon: DrawableResource, label: String, value: String, roboto: FontFamily, text3: Color, link: Boolean = false) {
    val colors = MaterialTheme.colorScheme
    Row(Modifier.fillMaxWidth().padding(vertical = 11.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(13.dp)) {
        Box(Modifier.size(38.dp).clip(RoundedCornerShape(11.dp)).background(colors.surfaceVariant), contentAlignment = Alignment.Center) {
            Image(painterResource(icon), null, Modifier.size(18.dp), colorFilter = ColorFilter.tint(colors.onSurfaceVariant))
        }
        Column(Modifier.weight(1f)) {
            Text(label, fontFamily = roboto, fontWeight = FontWeight.SemiBold, fontSize = 11.sp, color = text3)
            Text(value, fontFamily = roboto, fontWeight = if (link) FontWeight.SemiBold else FontWeight.Medium, fontSize = 14.sp,
                color = if (link) colors.primary else colors.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 2.dp))
        }
        if (link) Image(painterResource(Res.drawable.ic_chevron_right), null, Modifier.size(17.dp), colorFilter = ColorFilter.tint(text3))
    }
}

@Composable
private fun RowDivider() {
    val colors = MaterialTheme.colorScheme
    Box(Modifier.fillMaxWidth().padding(start = 51.dp).height(1.dp).background(colors.outline.copy(alpha = 0.7f)))
}

@Composable
private fun SecLabel(t: String, text3: Color) {
    Text(t, fontFamily = robotoFamily(), fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 0.8.sp, color = text3)
}

@Composable
private fun DeptBadge(e: Employee, roboto: FontFamily) {
    val c = Color(e.department.colorHex)
    Row(Modifier.clip(RoundedCornerShape(999.dp)).background(c.copy(alpha = 0.13f)).padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Box(Modifier.size(6.dp).clip(CircleShape).background(c))
        Text(e.department.label, fontFamily = roboto, fontWeight = FontWeight.Bold, fontSize = 11.5.sp, color = c)
    }
}

@Composable
private fun StatusBadge(active: Boolean, roboto: FontFamily) {
    val colors = MaterialTheme.colorScheme
    val c = if (active) Online else colors.onSurfaceVariant
    Row(Modifier.clip(RoundedCornerShape(999.dp)).background(c.copy(alpha = 0.13f)).padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Box(Modifier.size(6.dp).clip(CircleShape).background(c))
        Text(if (active) "Active" else "Inactive", fontFamily = roboto, fontWeight = FontWeight.Bold, fontSize = 11.5.sp, color = c)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SkillChips(e: Employee, roboto: FontFamily) {
    val colors = MaterialTheme.colorScheme
    if (e.skills.isEmpty()) {
        Text("—", fontFamily = roboto, fontSize = 13.sp, color = colors.onSurfaceVariant)
        return
    }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(7.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
        e.skills.forEach { s ->
            Text(s.label, fontFamily = roboto, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = colors.onSurface,
                modifier = Modifier.clip(RoundedCornerShape(999.dp)).background(colors.primary.copy(alpha = 0.16f))
                    .border(1.dp, colors.primary.copy(alpha = 0.5f), RoundedCornerShape(999.dp)).padding(horizontal = 12.dp, vertical = 6.dp))
        }
    }
}
