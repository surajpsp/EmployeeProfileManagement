package com.silentdev.employeeprofilemanagement.feature.employeeform.presentation.form

import com.silentdev.employeeprofilemanagement.feature.employeeform.domain.model.Department
import com.silentdev.employeeprofilemanagement.feature.employeeform.domain.model.EmploymentType
import com.silentdev.employeeprofilemanagement.feature.employeeform.domain.model.Gender
import com.silentdev.employeeprofilemanagement.feature.employeeform.domain.model.Skill
import kotlinx.datetime.LocalDate

/** A required form field; used as the key for inline errors + blur tracking. */
enum class FormField {
    FullName, Email, Phone, Address, Gender, Department, Skills, EmploymentType, JoiningDate, Salary
}

/** Picked resume metadata (bytes are not persisted in this build). */
data class ResumeDoc(val name: String, val sizeBytes: Long)

data class EmployeeForm(
    val fullName: String = "",
    val email: String = "",
    val phone: String = "",
    val address: String = "",
    val gender: Gender? = null,
    val department: Department? = null,
    val skills: Set<Skill> = emptySet(),
    val employmentType: EmploymentType? = null,
    val isActive: Boolean = true,
    val joiningDate: LocalDate? = null,
    val salary: String = "",
    val resume: ResumeDoc? = null,
    val profileImagePath: String? = null,
    val errors: Map<FormField, String> = emptyMap(),
    val touched: Set<FormField> = emptySet(),
) {
    fun errorFor(field: FormField): String? = if (field in touched) errors[field] else null
}

data class EmployeeFormState(
    val isEdit: Boolean = false,
    val form: EmployeeForm = EmployeeForm(),
    val canSubmit: Boolean = false,
    val isSubmitting: Boolean = false,
    val submitted: Boolean = false,
    val submitError: String? = null,
)
