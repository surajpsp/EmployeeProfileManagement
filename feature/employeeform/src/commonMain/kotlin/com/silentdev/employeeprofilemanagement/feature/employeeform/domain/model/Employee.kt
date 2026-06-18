package com.silentdev.employeeprofilemanagement.feature.employeeform.domain.model

import kotlinx.datetime.LocalDate

/**
 * Domain model for an employee. Persistence-agnostic; the data layer maps this
 * to/from the SQLDelight `EmployeeEntity` row.
 */
data class Employee(
    val id: String,
    val fullName: String,
    val title: String = "",
    val email: String,
    val phone: String,
    val normalizedPhone: String,
    val address: String,
    val gender: Gender,
    val department: Department,
    val skills: Set<Skill>,
    val employmentType: EmploymentType,
    val isActive: Boolean,
    val joiningDate: LocalDate,
    val salary: Double,
    val profileImagePath: String? = null,
    val resumeName: String? = null,
    val resumeSize: Long? = null,
    val createdAt: Long,
)
