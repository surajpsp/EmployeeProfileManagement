package com.silentdev.employeeprofilemanagement.feature.employeeform.presentation.form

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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.silentdev.employeeprofilemanagement.core_camera.CropDialog
import com.silentdev.employeeprofilemanagement.core_camera.PickedMedia
import com.silentdev.employeeprofilemanagement.core_camera.ProfilePhotoSheet
import com.silentdev.employeeprofilemanagement.core_camera.decodeToImageBitmap
import com.silentdev.employeeprofilemanagement.core_camera.loadProfileImage
import com.silentdev.employeeprofilemanagement.core_camera.rememberMediaPicker
import com.silentdev.employeeprofilemanagement.core_camera.saveProfileImage
import com.silentdev.employeeprofilemanagement.core_resource.generated.resources.Res
import com.silentdev.employeeprofilemanagement.core_resource.generated.resources.ic_back
import com.silentdev.employeeprofilemanagement.core_resource.generated.resources.ic_calendar
import com.silentdev.employeeprofilemanagement.core_resource.generated.resources.ic_camera
import com.silentdev.employeeprofilemanagement.core_resource.generated.resources.ic_check
import com.silentdev.employeeprofilemanagement.core_resource.generated.resources.ic_chevron_down
import com.silentdev.employeeprofilemanagement.core_resource.generated.resources.ic_close
import com.silentdev.employeeprofilemanagement.core_resource.generated.resources.ic_file
import com.silentdev.employeeprofilemanagement.core_resource.generated.resources.ic_users
import com.silentdev.employeeprofilemanagement.core_resource.outfitFamily
import com.silentdev.employeeprofilemanagement.core_resource.robotoFamily
import org.jetbrains.compose.resources.painterResource
import com.silentdev.employeeprofilemanagement.core_utils.FileConstraints
import com.silentdev.employeeprofilemanagement.core_utils.initials
import com.silentdev.employeeprofilemanagement.feature.employeeform.domain.model.Department
import com.silentdev.employeeprofilemanagement.feature.employeeform.domain.model.EmploymentType
import com.silentdev.employeeprofilemanagement.feature.employeeform.domain.model.Gender
import com.silentdev.employeeprofilemanagement.feature.employeeform.domain.model.Skill
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.koin.compose.viewmodel.koinViewModel

private val Success = Color(0xFF22C55E)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmployeeFormScreen(
    onNavigateBack: () -> Unit,
    employeeId: String? = null,
    viewModel: EmployeeFormViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val form = state.form
    val colors = MaterialTheme.colorScheme

    LaunchedEffect(employeeId) { viewModel.load(employeeId) }
    LaunchedEffect(state.submitted) { if (state.submitted) onNavigateBack() }

    var showPhotoSheet by remember { mutableStateOf(false) }
    var cropBytes by remember { mutableStateOf<ByteArray?>(null) }
    var croppedImage by remember { mutableStateOf<ImageBitmap?>(null) }
    var resumeError by remember { mutableStateOf<String?>(null) }

    // Edit mode: load the saved profile image so the preview shows the current photo.
    LaunchedEffect(form.profileImagePath) {
        val path = form.profileImagePath
        if (croppedImage == null && path != null) croppedImage = loadProfileImage(path)
    }

    val picker = rememberMediaPicker(
        onMediaPicked = { m: PickedMedia? -> if (m != null) { showPhotoSheet = false; cropBytes = m.bytes } },
        onDocumentPicked = { m: PickedMedia? ->
            if (m != null) {
                val err = FileConstraints.isAllowedResume(m.fileName, m.sizeBytes)
                if (err == null) {
                    resumeError = null
                    viewModel.onResume(m.fileName, m.sizeBytes)
                } else {
                    resumeError = err
                }
            }
        },
    )

    if (showPhotoSheet && cropBytes == null) {
        ProfilePhotoSheet(
            onTakePhoto = { showPhotoSheet = false; picker.captureFromCamera() },
            onGallery = { showPhotoSheet = false; picker.pickFromGallery() },
            onDismiss = { showPhotoSheet = false },
        )
    }
    cropBytes?.let { bytes ->
        CropDialog(
            bytes = bytes,
            onCancel = { cropBytes = null },
            onConfirm = { out ->
                croppedImage = decodeToImageBitmap(out)
                viewModel.onProfileImage(saveProfileImage(out))
                cropBytes = null
            },
        )
    }

    CompositionLocalProvider(LocalTextStyle provides LocalTextStyle.current.copy(fontFamily = robotoFamily())) {
    Scaffold(
        containerColor = colors.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (state.isEdit) "Edit Employee" else "Add Employee",
                        fontFamily = outfitFamily(), fontWeight = FontWeight.Bold, fontSize = 19.sp,
                    )
                },
                navigationIcon = {
                    Box(
                        Modifier.padding(start = 8.dp).size(38.dp).clip(RoundedCornerShape(12.dp))
                            .background(colors.surface).border(1.dp, colors.outline, RoundedCornerShape(12.dp))
                            .clickable { onNavigateBack() },
                        contentAlignment = Alignment.Center,
                    ) {
                        Image(painterResource(Res.drawable.ic_back), null, Modifier.size(20.dp), colorFilter = ColorFilter.tint(colors.onSurface))
                    }
                },
                actions = {
                    Text(
                        if (state.isEdit) "Editing" else "New", color = colors.onSurfaceVariant, fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(end = 16.dp),
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colors.background, titleContentColor = colors.onSurface),
            )
        },
        bottomBar = { SubmitBar(state, onSubmit = viewModel::submit) },
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding)
                .verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(17.dp),
        ) {
            ProfilePicker(name = form.fullName, photo = croppedImage, onPick = { showPhotoSheet = true })

            Field(
                "Full Name", required = true, error = form.errorFor(FormField.FullName),
                ok = if (form.fullName.isNotBlank() && form.errors[FormField.FullName] == null) "Looks good" else null,
            ) {
                PlainField(form.fullName, viewModel::onFullName, isError = form.errorFor(FormField.FullName) != null,
                    onBlur = { viewModel.onBlur(FormField.FullName) }, placeholder = "Ava Thompson")
            }

            Field("Email", required = true, error = form.errorFor(FormField.Email)) {
                PlainField(form.email, viewModel::onEmail, isError = form.errorFor(FormField.Email) != null,
                    keyboard = KeyboardType.Email, onBlur = { viewModel.onBlur(FormField.Email) }, placeholder = "name@company.com")
            }

            Field("Phone", required = true, error = form.errorFor(FormField.Phone),
                hint = "Stored normalized: digits only, +91 / leading 0 stripped") {
                PlainField(form.phone, viewModel::onPhone, isError = form.errorFor(FormField.Phone) != null,
                    keyboard = KeyboardType.Phone, onBlur = { viewModel.onBlur(FormField.Phone) }, placeholder = "+91 98200 11234")
            }

            Field("Address", required = true, error = form.errorFor(FormField.Address)) {
                PlainField(form.address, viewModel::onAddress, isError = form.errorFor(FormField.Address) != null,
                    singleLine = false, onBlur = { viewModel.onBlur(FormField.Address) }, placeholder = "Street, City, State")
            }

            Field("Gender", required = true, error = form.errorFor(FormField.Gender)) {
                SegmentedRow(Gender.entries, { it.label }, form.gender, viewModel::onGender)
            }

            Field("Department", required = true, error = form.errorFor(FormField.Department)) {
                EnumDropdown(form.department?.label, "Select department", Department.entries, { it.label }, viewModel::onDepartment)
            }

            Field("Skills", required = true, error = form.errorFor(FormField.Skills), hint = "Choose at least one") {
                ChipFlow(Skill.entries, { it.label }, form.skills, viewModel::onToggleSkill)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(Modifier.weight(1f)) {
                    Field("Employment Type", required = true, error = form.errorFor(FormField.EmploymentType)) {
                        EnumDropdown(form.employmentType?.label, "Select", EmploymentType.entries, { it.label }, viewModel::onEmploymentType)
                    }
                }
                Box(Modifier.width(118.dp)) {
                    Field("Active") {
                        Row(
                            Modifier.fillMaxWidth().height(56.dp)
                                .border(1.5.dp, colors.outline, RoundedCornerShape(12.dp)).padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Switch(checked = form.isActive, onCheckedChange = viewModel::onActiveChange)
                            Spacer(Modifier.width(6.dp))
                            Text(if (form.isActive) "On" else "Off", fontSize = 13.sp,
                                color = colors.onSurfaceVariant, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(Modifier.weight(1f)) {
                    Field("Joining Date", required = true, error = form.errorFor(FormField.JoiningDate)) {
                        DateField(form.joiningDate?.toString(), viewModel::onJoiningDate, form.errorFor(FormField.JoiningDate) != null)
                    }
                }
                Box(Modifier.weight(1f)) {
                    Field("Salary (annual)", required = true, error = form.errorFor(FormField.Salary)) {
                        PlainField(form.salary, viewModel::onSalary, isError = form.errorFor(FormField.Salary) != null,
                            keyboard = KeyboardType.Number, prefix = "₹", onBlur = { viewModel.onBlur(FormField.Salary) }, placeholder = "0")
                    }
                }
            }

            Field("Resume / Document (optional)", error = resumeError, hint = "PDF, DOC or DOCX · max 5 MB") {
                ResumeRow(
                    form.resume?.name, form.resume?.sizeBytes,
                    onPick = { resumeError = null; picker.pickDocument() },
                    onClear = { resumeError = null; viewModel.onResumeCleared() },
                )
            }

            Spacer(Modifier.height(8.dp))
        }
    }
    }
}

@Composable
private fun Field(
    label: String, required: Boolean = false, error: String? = null,
    hint: String? = null, ok: String? = null, content: @Composable () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
        Row {
            Text(label, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = colors.onSurfaceVariant)
            if (required) Text(" *", fontSize = 12.5.sp, color = colors.error)
        }
        content()
        when {
            error != null -> Text(error, fontSize = 11.5.sp, color = colors.error, fontWeight = FontWeight.Medium)
            ok != null -> Text(ok, fontSize = 11.5.sp, color = Success, fontWeight = FontWeight.Medium)
            hint != null -> Text(hint, fontSize = 11.sp, color = colors.onSurfaceVariant)
        }
    }
}

@Composable
private fun PlainField(
    value: String, onChange: (String) -> Unit, isError: Boolean, singleLine: Boolean = true,
    keyboard: KeyboardType = KeyboardType.Text, prefix: String? = null, placeholder: String = "", onBlur: () -> Unit = {},
) {
    var wasFocused by remember { mutableStateOf(false) }
    OutlinedTextField(
        value = value, onValueChange = onChange,
        modifier = Modifier.fillMaxWidth().onFocusChanged { st ->
            if (wasFocused && !st.isFocused) onBlur(); wasFocused = st.isFocused
        },
        singleLine = singleLine, isError = isError,
        prefix = prefix?.let { { Text(it) } }, placeholder = { Text(placeholder) },
        keyboardOptions = KeyboardOptions(keyboardType = keyboard), shape = RoundedCornerShape(12.dp),
    )
}

@Composable
private fun <T> SegmentedRow(options: List<T>, label: (T) -> String, selected: T?, onSelect: (T) -> Unit) {
    val colors = MaterialTheme.colorScheme
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { opt ->
            val on = opt == selected
            Box(
                Modifier.weight(1f).height(46.dp).clip(RoundedCornerShape(12.dp))
                    .background(if (on) colors.primary.copy(alpha = 0.15f) else colors.surface)
                    .border(1.5.dp, if (on) colors.primary else colors.outline, RoundedCornerShape(12.dp))
                    .clickable { onSelect(opt) },
                contentAlignment = Alignment.Center,
            ) {
                Text(label(opt), fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold,
                    color = if (on) colors.onSurface else colors.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun <T> EnumDropdown(value: String?, placeholder: String, options: List<T>, label: (T) -> String, onSelect: (T) -> Unit) {
    val colors = MaterialTheme.colorScheme
    var open by remember { mutableStateOf(false) }
    Box {
        Row(
            Modifier.fillMaxWidth().height(52.dp).clip(RoundedCornerShape(12.dp))
                .border(1.5.dp, colors.outline, RoundedCornerShape(12.dp)).clickable { open = true }.padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(value ?: placeholder, fontSize = 14.sp,
                color = if (value != null) colors.onSurface else colors.onSurfaceVariant,
                maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, false))
            Image(painterResource(Res.drawable.ic_chevron_down), null, Modifier.size(18.dp), colorFilter = ColorFilter.tint(colors.onSurfaceVariant))
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            options.forEach { opt -> DropdownMenuItem(text = { Text(label(opt)) }, onClick = { onSelect(opt); open = false }) }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun <T> ChipFlow(options: List<T>, label: (T) -> String, selected: Set<T>, onToggle: (T) -> Unit) {
    val colors = MaterialTheme.colorScheme
    FlowRow(horizontalArrangement = Arrangement.spacedBy(7.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
        options.forEach { opt ->
            val sel = opt in selected
            Box(
                Modifier.clip(RoundedCornerShape(999.dp))
                    .background(if (sel) colors.primary.copy(alpha = 0.16f) else colors.surface)
                    .border(1.dp, if (sel) colors.primary.copy(alpha = 0.5f) else Color.Transparent, RoundedCornerShape(999.dp))
                    .clickable { onToggle(opt) }.padding(horizontal = 12.dp, vertical = 7.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (sel) Image(painterResource(Res.drawable.ic_check), null, Modifier.size(12.dp), colorFilter = ColorFilter.tint(colors.onSurface))
                    Text(label(opt), fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
                        color = if (sel) colors.onSurface else colors.onSurfaceVariant)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DateField(value: String?, onPicked: (LocalDate) -> Unit, isError: Boolean) {
    val colors = MaterialTheme.colorScheme
    var show by remember { mutableStateOf(false) }
    Row(
        Modifier.fillMaxWidth().height(52.dp).clip(RoundedCornerShape(12.dp))
            .border(1.5.dp, if (isError) colors.error else colors.outline, RoundedCornerShape(12.dp))
            .clickable { show = true }.padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(value ?: "Select date", fontSize = 14.sp, color = if (value != null) colors.onSurface else colors.onSurfaceVariant)
        Image(painterResource(Res.drawable.ic_calendar), null, Modifier.size(18.dp), colorFilter = ColorFilter.tint(colors.onSurfaceVariant))
    }
    if (show) {
        val pickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { show = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { millis ->
                        onPicked(Instant.fromEpochMilliseconds(millis).toLocalDateTime(TimeZone.UTC).date)
                    }
                    show = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { show = false }) { Text("Cancel") } },
        ) { DatePicker(state = pickerState) }
    }
}

@Composable
private fun ResumeRow(name: String?, size: Long?, onPick: () -> Unit, onClear: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).border(1.5.dp, colors.outline, RoundedCornerShape(12.dp))
            .clickable(enabled = name == null) { onPick() }.padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(11.dp),
    ) {
        Box(Modifier.size(38.dp).clip(RoundedCornerShape(10.dp)).background(Color(0x24FF6F61)), contentAlignment = Alignment.Center) {
            Image(painterResource(Res.drawable.ic_file), null, Modifier.size(18.dp), colorFilter = ColorFilter.tint(Color(0xFFFF6F61)))
        }
        Column(Modifier.weight(1f)) {
            Text(name ?: "Attach a document", fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                color = colors.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(size?.let { FileConstraints.formatSize(it) } ?: "Optional", fontSize = 11.sp, color = colors.onSurfaceVariant)
        }
        if (name != null) {
            Box(Modifier.size(30.dp).clip(CircleShape).background(colors.surfaceVariant).clickable { onClear() }, contentAlignment = Alignment.Center) {
                Image(painterResource(Res.drawable.ic_close), null, Modifier.size(14.dp), colorFilter = ColorFilter.tint(colors.onSurfaceVariant))
            }
        }
    }
}

@Composable
private fun ProfilePicker(name: String, photo: ImageBitmap?, onPick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Box(Modifier.fillMaxWidth().padding(vertical = 4.dp), contentAlignment = Alignment.Center) {
        Box {
            if (photo != null) {
                Image(
                    bitmap = photo, contentDescription = null, contentScale = ContentScale.Crop,
                    modifier = Modifier.size(92.dp).clip(CircleShape).clickable { onPick() },
                )
            } else if (name.isNotBlank()) {
                Box(Modifier.size(92.dp).clip(CircleShape).background(colors.primary).clickable { onPick() }, contentAlignment = Alignment.Center) {
                    Text(name.initials(), fontFamily = outfitFamily(), fontSize = 32.sp, fontWeight = FontWeight.Bold, color = colors.onPrimary)
                }
            } else {
                Box(Modifier.size(92.dp).clip(CircleShape).background(colors.surfaceVariant)
                    .border(2.dp, colors.outline, CircleShape).clickable { onPick() }, contentAlignment = Alignment.Center) {
                    Image(painterResource(Res.drawable.ic_users), null, Modifier.size(34.dp), colorFilter = ColorFilter.tint(colors.onSurfaceVariant))
                }
            }
            Box(
                Modifier.size(32.dp).clip(CircleShape).background(colors.primary)
                    .border(3.dp, colors.background, CircleShape).align(Alignment.BottomEnd).clickable { onPick() },
                contentAlignment = Alignment.Center,
            ) {
                Image(painterResource(Res.drawable.ic_camera), null, Modifier.size(16.dp), colorFilter = ColorFilter.tint(colors.onPrimary))
            }
        }
    }
}

@Composable
private fun SubmitBar(state: EmployeeFormState, onSubmit: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val errorCount = state.form.errors.size
    Column(Modifier.fillMaxWidth().background(colors.surface).navigationBarsPadding().imePadding()) {
        HorizontalDivider(color = colors.outline)
        Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            state.submitError?.let { Text(it, fontSize = 11.5.sp, color = colors.error, modifier = Modifier.fillMaxWidth()) }
            if (!state.canSubmit && errorCount > 0) {
                Text(
                    if (errorCount == 1) "Please fill the 1 remaining field to continue"
                    else "Please fill the $errorCount remaining fields to continue",
                    fontSize = 11.5.sp, color = colors.error, fontWeight = FontWeight.Medium,
                    modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center,
                )
            }
            Box(
                Modifier.fillMaxWidth().height(52.dp).clip(RoundedCornerShape(28.dp))
                    .background(if (state.canSubmit) colors.primary else colors.surfaceVariant)
                    .clickable(enabled = state.canSubmit && !state.isSubmitting) { onSubmit() },
                contentAlignment = Alignment.Center,
            ) {
                if (state.isSubmitting) {
                    CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp, color = colors.onPrimary)
                } else {
                    Text(if (state.isEdit) "Save Changes" else "Add Employee", fontFamily = outfitFamily(), fontSize = 16.sp, fontWeight = FontWeight.Bold,
                        color = if (state.canSubmit) colors.onPrimary else colors.onSurfaceVariant)
                }
            }
        }
    }
}
