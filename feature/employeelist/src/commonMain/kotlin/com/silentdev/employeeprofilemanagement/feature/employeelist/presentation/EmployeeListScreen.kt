package com.silentdev.employeeprofilemanagement.feature.employeelist.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.silentdev.employeeprofilemanagement.core_resource.generated.resources.Res
import com.silentdev.employeeprofilemanagement.core_resource.generated.resources.ic_close
import com.silentdev.employeeprofilemanagement.core_resource.generated.resources.ic_filter
import com.silentdev.employeeprofilemanagement.core_resource.generated.resources.ic_plus
import com.silentdev.employeeprofilemanagement.core_resource.generated.resources.ic_search
import com.silentdev.employeeprofilemanagement.core_resource.generated.resources.ic_sort
import com.silentdev.employeeprofilemanagement.core_resource.generated.resources.ic_trash
import com.silentdev.employeeprofilemanagement.core_camera.loadProfileImage
import com.silentdev.employeeprofilemanagement.core_resource.outfitFamily
import com.silentdev.employeeprofilemanagement.core_resource.robotoFamily
import com.silentdev.employeeprofilemanagement.core_utils.initials
import com.silentdev.employeeprofilemanagement.feature.employeelist.domain.model.Employee
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.viewmodel.koinViewModel

private val Online = Color(0xFF22C55E)

@Composable
fun EmployeeListScreen(
    onAdd: () -> Unit,
    onOpenDetail: (String) -> Unit,
    viewModel: EmployeeListViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val query by viewModel.liveQuery.collectAsStateWithLifecycle()
    val undoTarget by viewModel.undoTarget.collectAsStateWithLifecycle()
    val colors = MaterialTheme.colorScheme
    val outfit = outfitFamily()
    val roboto = robotoFamily()
    val text3 = colors.onSurfaceVariant.copy(alpha = 0.65f)

    var recentsCleared by remember { mutableStateOf(false) }
    val recents = remember(state.employees) { state.employees.take(5) }

    var showFilter by remember { mutableStateOf(false) }
    var showSort by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<Employee?>(null) }

    pendingDelete?.let { target ->
        DeleteConfirmDialog(
            name = target.fullName,
            onCancel = { pendingDelete = null },
            onConfirm = { viewModel.deleteWithUndo(target); pendingDelete = null },
        )
    }

    if (showFilter) {
        FilterSheet(
            allEmployees = state.allEmployees,
            current = state.filter,
            onApply = { viewModel.onApplyFilter(it); showFilter = false },
            onDismiss = { showFilter = false },
        )
    }
    if (showSort) {
        SortSheet(
            current = state.sortBy,
            onApply = { viewModel.onSort(it); showSort = false },
            onDismiss = { showSort = false },
        )
    }

    Box(Modifier.fillMaxSize().background(colors.background)) {
        Column(Modifier.fillMaxSize()) {

            // ---- Header ----
            Row(
                Modifier.fillMaxWidth().padding(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "Employees",
                        fontFamily = outfit, fontWeight = FontWeight.Bold, fontSize = 26.sp,
                        color = colors.onSurface, lineHeight = 28.sp,
                    )
                    Text(
                        "${state.totalCount} people · ${state.activeCount} active",
                        fontFamily = roboto, fontSize = 12.5.sp, color = colors.onSurfaceVariant,
                        modifier = Modifier.padding(top = 3.dp),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButtonBox(
                        Res.drawable.ic_filter, colors.onSurface,
                        badge = state.filter.activeGroups.takeIf { it > 0 },
                        onClick = { showFilter = true },
                    )
                    IconButtonBox(Res.drawable.ic_sort, colors.onSurface, onClick = { showSort = true })
                }
            }

            // ---- Search ----
            Row(
                Modifier.padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 10.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.surface)
                    .border(1.dp, colors.outline, RoundedCornerShape(14.dp))
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Image(
                    painterResource(Res.drawable.ic_search), null,
                    Modifier.size(19.dp), colorFilter = ColorFilter.tint(text3),
                )
                Box(Modifier.weight(1f)) {
                    if (query.isEmpty()) {
                        Text(
                            "Search name, email, department",
                            fontFamily = roboto, fontSize = 14.sp, color = text3,
                        )
                    }
                    BasicTextField(
                        value = query,
                        onValueChange = viewModel::onQuery,
                        singleLine = true,
                        textStyle = TextStyle(fontFamily = roboto, fontSize = 14.sp, color = colors.onSurface),
                        cursorBrush = SolidColor(colors.primary),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                if (query.isNotEmpty()) {
                    Image(
                        painterResource(Res.drawable.ic_close), null,
                        Modifier.size(16.dp).clickable { viewModel.onQuery("") },
                        colorFilter = ColorFilter.tint(text3),
                    )
                }
            }

            // ---- Recently viewed ----
            if (!recentsCleared && recents.isNotEmpty()) {
                Row(
                    Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        "RECENTLY VIEWED",
                        fontFamily = roboto, fontWeight = FontWeight.Bold, fontSize = 11.sp,
                        letterSpacing = 0.8.sp, color = text3,
                    )
                    Text(
                        "Clear all",
                        fontFamily = roboto, fontWeight = FontWeight.Bold, fontSize = 11.sp,
                        color = colors.primary,
                        modifier = Modifier.clip(RoundedCornerShape(6.dp))
                            .clickable { recentsCleared = true }.padding(4.dp),
                    )
                }
                LazyRow(
                    Modifier.fillMaxWidth().padding(bottom = 6.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(recents, key = { it.id }) { e ->
                        Column(
                            Modifier.width(56.dp).clickable { onOpenDetail(e.id) },
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            RingAvatar(e)
                            Text(
                                e.fullName.substringBefore(' '),
                                fontFamily = roboto, fontWeight = FontWeight.SemiBold, fontSize = 10.5.sp,
                                color = colors.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            // ---- List ----
            LazyColumn(
                Modifier.fillMaxSize().padding(horizontal = 16.dp),
                contentPadding = PaddingValues(top = 8.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(11.dp),
            ) {
                items(state.employees, key = { it.id }) { e ->
                    SwipeToDeleteCard(onRequestDelete = { pendingDelete = e }) {
                        EmployeeCard(e, outfit, roboto, text3, onClick = { onOpenDetail(e.id) })
                    }
                }
            }
        }

        // ---- FAB ----
        Box(
            Modifier.align(Alignment.BottomEnd).padding(end = 18.dp, bottom = 18.dp)
                .size(58.dp)
                .shadow(10.dp, RoundedCornerShape(20.dp))
                .clip(RoundedCornerShape(20.dp))
                .background(colors.primary)
                .clickable { onAdd() },
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painterResource(Res.drawable.ic_plus), null,
                Modifier.size(26.dp), colorFilter = ColorFilter.tint(colors.onPrimary),
            )
        }

        // ---- Undo snackbar ----
        undoTarget?.let { deleted ->
            Box(
                Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
            ) {
                UndoSnackbar(name = deleted.fullName, onUndo = { viewModel.undoDelete() })
            }
        }
    }
}

/** Swipe-left a card to request deletion (a confirm dialog follows). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SwipeToDeleteCard(onRequestDelete: () -> Unit, content: @Composable () -> Unit) {
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            // Don't actually dismiss — show the confirm dialog and snap the card back.
            if (value == SwipeToDismissBoxValue.EndToStart) onRequestDelete()
            false
        },
    )
    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromStartToEnd = false,
        backgroundContent = {
            Box(
                Modifier.fillMaxSize().clip(RoundedCornerShape(18.dp)).background(Color(0xFFFF6F61))
                    .padding(end = 24.dp),
                contentAlignment = Alignment.CenterEnd,
            ) {
                Image(
                    painterResource(Res.drawable.ic_trash), null,
                    Modifier.size(22.dp), colorFilter = ColorFilter.tint(Color.White),
                )
            }
        },
    ) { content() }
}

@Composable
private fun IconButtonBox(icon: DrawableResource, tint: Color, badge: Int? = null, onClick: () -> Unit = {}) {
    val colors = MaterialTheme.colorScheme
    Box(Modifier.size(40.dp)) {
        Box(
            Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(colors.surface)
                .border(1.dp, colors.outline, RoundedCornerShape(12.dp))
                .clickable { onClick() },
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painterResource(icon), null,
                Modifier.size(20.dp), colorFilter = ColorFilter.tint(tint),
            )
        }
        if (badge != null) {
            Box(
                Modifier.align(Alignment.TopEnd).offset(x = 5.dp, y = (-5).dp)
                    .size(18.dp).clip(CircleShape).background(colors.error),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    badge.toString(),
                    fontFamily = robotoFamily(), fontWeight = FontWeight.Bold,
                    fontSize = 11.sp, color = Color.White,
                )
            }
        }
    }
}

@Composable
private fun rememberAvatarBitmap(path: String?): ImageBitmap? {
    var bmp by remember(path) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(path) { bmp = path?.let { loadProfileImage(it) } }
    return bmp
}

@Composable
private fun RingAvatar(e: Employee) {
    val colors = MaterialTheme.colorScheme
    val c = avatarColor(e.id)
    val avatar = rememberAvatarBitmap(e.profileImagePath)
    Box(Modifier.size(54.dp).clip(CircleShape).background(c), contentAlignment = Alignment.Center) {
        Box(Modifier.size(49.dp).clip(CircleShape).background(colors.surface), contentAlignment = Alignment.Center) {
            Box(Modifier.size(45.dp).clip(CircleShape).background(c), contentAlignment = Alignment.Center) {
                if (avatar != null) {
                    Image(avatar, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                } else {
                    Text(
                        e.fullName.initials(),
                        fontFamily = outfitFamily(), fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White,
                    )
                }
            }
        }
    }
}

@Composable
private fun EmployeeCard(
    e: Employee,
    outfit: FontFamily,
    roboto: FontFamily,
    text3: Color,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Row(
        Modifier.fillMaxWidth()
            .shadow(1.dp, RoundedCornerShape(18.dp))
            .clip(RoundedCornerShape(18.dp))
            .background(colors.surface)
            .border(1.dp, colors.outline, RoundedCornerShape(18.dp))
            .clickable { onClick() }
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(13.dp),
    ) {
        val avatar = rememberAvatarBitmap(e.profileImagePath)
        Box(Modifier.size(50.dp)) {
            Box(
                Modifier.size(50.dp).clip(CircleShape).background(avatarColor(e.id)),
                contentAlignment = Alignment.Center,
            ) {
                if (avatar != null) {
                    Image(avatar, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                } else {
                    Text(
                        e.fullName.initials(),
                        fontFamily = outfit, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.White,
                    )
                }
            }
            Box(
                Modifier.align(Alignment.BottomEnd).size(14.dp).clip(CircleShape).background(colors.surface),
                contentAlignment = Alignment.Center,
            ) {
                Box(Modifier.size(10.dp).clip(CircleShape).background(if (e.isActive) Online else text3))
            }
        }

        Column(Modifier.weight(1f)) {
            Text(
                e.fullName,
                fontFamily = outfit, fontWeight = FontWeight.SemiBold, fontSize = 15.5.sp,
                color = colors.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
            Text(
                e.title,
                fontFamily = roboto, fontSize = 12.sp, color = colors.onSurfaceVariant,
                maxLines = 1, overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 2.dp, bottom = 8.dp),
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                DeptBadge(e, roboto)
                TypeChip(e.employmentType.label, roboto)
            }
        }

        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                shortINR(e.salary),
                fontFamily = outfit, fontWeight = FontWeight.Bold, fontSize = 14.5.sp, color = colors.onSurface,
            )
            Text(
                monthYear(e.joiningDate),
                fontFamily = roboto, fontSize = 10.5.sp, color = text3,
            )
        }
    }
}

@Composable
private fun DeptBadge(e: Employee, roboto: FontFamily) {
    val c = Color(e.department.colorHex)
    Row(
        Modifier.clip(RoundedCornerShape(999.dp)).background(c.copy(alpha = 0.13f))
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Box(Modifier.size(6.dp).clip(CircleShape).background(c))
        Text(
            e.department.label,
            fontFamily = roboto, fontWeight = FontWeight.Bold, fontSize = 10.5.sp, color = c,
        )
    }
}

@Composable
private fun TypeChip(label: String, roboto: FontFamily) {
    val colors = MaterialTheme.colorScheme
    Text(
        label,
        fontFamily = roboto, fontWeight = FontWeight.SemiBold, fontSize = 11.sp,
        color = colors.onSurfaceVariant,
        modifier = Modifier.clip(RoundedCornerShape(7.dp)).background(colors.surfaceVariant)
            .padding(horizontal = 9.dp, vertical = 4.dp),
    )
}
