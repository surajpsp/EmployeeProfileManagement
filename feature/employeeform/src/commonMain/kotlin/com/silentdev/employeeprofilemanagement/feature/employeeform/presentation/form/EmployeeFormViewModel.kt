package com.silentdev.employeeprofilemanagement.feature.employeeform.presentation.form

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.silentdev.employeeprofilemanagement.core_utils.PhoneNormalizer
import com.silentdev.employeeprofilemanagement.core_utils.Validators
import com.silentdev.employeeprofilemanagement.core_utils.normalizedEmail
import com.silentdev.employeeprofilemanagement.feature.employeeform.domain.model.Department
import com.silentdev.employeeprofilemanagement.feature.employeeform.domain.model.Employee
import com.silentdev.employeeprofilemanagement.feature.employeeform.domain.model.EmploymentType
import com.silentdev.employeeprofilemanagement.feature.employeeform.domain.model.Gender
import com.silentdev.employeeprofilemanagement.feature.employeeform.domain.model.Skill
import com.silentdev.employeeprofilemanagement.feature.employeeform.domain.repository.DuplicateIndex
import com.silentdev.employeeprofilemanagement.feature.employeeform.domain.usecase.GetDuplicateIndexUseCase
import com.silentdev.employeeprofilemanagement.feature.employeeform.domain.usecase.GetEmployeeUseCase
import com.silentdev.employeeprofilemanagement.feature.employeeform.domain.usecase.SaveEmployeeUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.random.Random
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

@OptIn(ExperimentalTime::class)
class EmployeeFormViewModel(
    private val saveEmployee: SaveEmployeeUseCase,
    private val getDuplicateIndex: GetDuplicateIndexUseCase,
    private val getEmployee: GetEmployeeUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(EmployeeFormState())
    val state: StateFlow<EmployeeFormState> = _state.asStateFlow()

    private var duplicates: DuplicateIndex = DuplicateIndex.EMPTY
    // Edit mode: preserve id/createdAt/title that the form has no input for.
    private var editingId: String? = null
    private var editingCreatedAt: Long? = null
    private var editingTitle: String = ""
    // The employee's own email/phone are exempt from the "already exists" check while editing.
    private var editingEmail: String = ""
    private var editingPhone: String = ""
    private val today: LocalDate =
        Instant.fromEpochMilliseconds(nowMillis()).toLocalDateTime(TimeZone.currentSystemDefault()).date

    init {
        viewModelScope.launch {
            duplicates = runCatching { getDuplicateIndex() }.getOrDefault(DuplicateIndex.EMPTY)
            mutate { it }
        }
    }

    /** Load an existing employee into the form (edit mode). No-op for blank id. */
    fun load(id: String?) {
        if (id.isNullOrBlank() || editingId == id) return
        viewModelScope.launch {
            val e = runCatching { getEmployee(id) }.getOrNull() ?: return@launch
            editingId = e.id
            editingCreatedAt = e.createdAt
            editingTitle = e.title
            editingEmail = e.email.normalizedEmail()
            editingPhone = e.normalizedPhone
            // exclude own email/phone from duplicate checks
            duplicates = runCatching { getDuplicateIndex(e.id) }.getOrDefault(DuplicateIndex.EMPTY)
            _state.update { it.copy(isEdit = true, form = validateAll(e.toForm(), touchAll = false), canSubmit = true) }
        }
    }

    private fun Employee.toForm(): EmployeeForm = EmployeeForm(
        fullName = fullName,
        email = email,
        phone = phone,
        address = address,
        gender = gender,
        department = department,
        skills = skills,
        employmentType = employmentType,
        isActive = isActive,
        joiningDate = joiningDate,
        salary = salary.toLong().toString(),
        resume = resumeName?.let { ResumeDoc(it, resumeSize ?: 0L) },
        profileImagePath = profileImagePath,
    )

    fun onFullName(v: String) = mutate { it.copy(fullName = v) }
    fun onEmail(v: String) = mutate { it.copy(email = v) }
    fun onPhone(v: String) = mutate { it.copy(phone = v) }
    fun onAddress(v: String) = mutate { it.copy(address = v) }
    fun onGender(v: Gender) = touchAnd(FormField.Gender) { it.copy(gender = v) }
    fun onDepartment(v: Department) = touchAnd(FormField.Department) { it.copy(department = v) }
    fun onEmploymentType(v: EmploymentType) = touchAnd(FormField.EmploymentType) { it.copy(employmentType = v) }
    fun onActiveChange(v: Boolean) = mutate { it.copy(isActive = v) }
    fun onJoiningDate(v: LocalDate) = touchAnd(FormField.JoiningDate) { it.copy(joiningDate = v) }
    fun onSalary(v: String) = mutate { it.copy(salary = v.filter { c -> c.isDigit() }) }
    fun onResume(name: String, sizeBytes: Long) = mutate { it.copy(resume = ResumeDoc(name, sizeBytes)) }
    fun onResumeCleared() = mutate { it.copy(resume = null) }
    fun onProfileImage(path: String?) = mutate { it.copy(profileImagePath = path) }

    fun onToggleSkill(skill: Skill) = touchAnd(FormField.Skills) { form ->
        val next = if (skill in form.skills) form.skills - skill else form.skills + skill
        form.copy(skills = next)
    }

    fun onBlur(field: FormField) = mutate { it.copy(touched = it.touched + field) }

    fun submit() {
        val form = validateAll(_state.value.form, touchAll = true)
        if (form.errors.isNotEmpty()) {
            _state.update { it.copy(form = form, canSubmit = false) }
            return
        }
        _state.update { it.copy(isSubmitting = true, submitError = null) }
        viewModelScope.launch {
            val result = runCatching { saveEmployee(form.toEmployee()) }
            _state.update {
                result.fold(
                    onSuccess = { _ -> it.copy(isSubmitting = false, submitted = true) },
                    onFailure = { e -> it.copy(isSubmitting = false, submitError = e.message ?: "Failed to save employee") },
                )
            }
        }
    }

    private fun touchAnd(field: FormField, transform: (EmployeeForm) -> EmployeeForm) =
        mutate { transform(it).copy(touched = it.touched + field) }

    private fun mutate(transform: (EmployeeForm) -> EmployeeForm) {
        _state.update { s ->
            val validated = validateAll(transform(s.form), touchAll = false)
            s.copy(form = validated, canSubmit = validated.errors.isEmpty())
        }
    }

    private fun validateAll(form: EmployeeForm, touchAll: Boolean): EmployeeForm {
        val errors = buildMap {
            validate(FormField.FullName, form)?.let { put(FormField.FullName, it) }
            validate(FormField.Email, form)?.let { put(FormField.Email, it) }
            validate(FormField.Phone, form)?.let { put(FormField.Phone, it) }
            validate(FormField.Address, form)?.let { put(FormField.Address, it) }
            validate(FormField.Gender, form)?.let { put(FormField.Gender, it) }
            validate(FormField.Department, form)?.let { put(FormField.Department, it) }
            validate(FormField.Skills, form)?.let { put(FormField.Skills, it) }
            validate(FormField.EmploymentType, form)?.let { put(FormField.EmploymentType, it) }
            validate(FormField.JoiningDate, form)?.let { put(FormField.JoiningDate, it) }
            validate(FormField.Salary, form)?.let { put(FormField.Salary, it) }
        }
        val touched = if (touchAll) FormField.entries.toSet() else form.touched
        return form.copy(errors = errors, touched = touched)
    }

    private fun validate(field: FormField, form: EmployeeForm): String? = when (field) {
        FormField.FullName -> Validators.fullName(form.fullName)
        FormField.Email -> Validators.email(form.email)
            ?: form.email.normalizedEmail().let { e ->
                if (e != editingEmail && duplicates.hasEmail(e)) "An employee with this email already exists" else null
            }
        FormField.Phone -> Validators.phone(form.phone)
            ?: PhoneNormalizer.normalize(form.phone).let { p ->
                if (p != editingPhone && duplicates.hasPhone(p)) "An employee with this phone already exists" else null
            }
        FormField.Address -> Validators.address(form.address)
        FormField.Gender -> if (form.gender == null) "Gender is required" else null
        FormField.Department -> if (form.department == null) "Department is required" else null
        FormField.Skills -> Validators.skills(form.skills)
        FormField.EmploymentType -> if (form.employmentType == null) "Employment type is required" else null
        FormField.JoiningDate -> Validators.joiningDate(form.joiningDate, today)
        FormField.Salary -> Validators.salary(form.salary)
    }

    private fun EmployeeForm.toEmployee(): Employee = Employee(
        id = editingId ?: generateId(),
        fullName = fullName.trim(),
        title = editingTitle,
        email = email.normalizedEmail(),
        phone = phone.trim(),
        normalizedPhone = PhoneNormalizer.normalize(phone),
        address = address.trim(),
        gender = gender!!,
        department = department!!,
        skills = skills,
        employmentType = employmentType!!,
        isActive = isActive,
        joiningDate = joiningDate!!,
        salary = salary.trim().toDouble(),
        profileImagePath = profileImagePath,
        resumeName = resume?.name,
        resumeSize = resume?.sizeBytes,
        createdAt = editingCreatedAt ?: nowMillis(),
    )

    private fun nowMillis(): Long = Clock.System.now().toEpochMilliseconds()

    private fun generateId(): String = "emp_${nowMillis()}_${Random.nextInt(1000, 9999)}"
}
