package com.silentdev.employeeprofilemanagement.feature.employeedetail.data

import com.silentdev.employeeprofilemanagement.db.EmployeeEntity
import com.silentdev.employeeprofilemanagement.feature.employeedetail.domain.model.Department
import com.silentdev.employeeprofilemanagement.feature.employeedetail.domain.model.Employee
import com.silentdev.employeeprofilemanagement.feature.employeedetail.domain.model.EmploymentType
import com.silentdev.employeeprofilemanagement.feature.employeedetail.domain.model.Gender
import com.silentdev.employeeprofilemanagement.feature.employeedetail.domain.model.Skill
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.toLocalDateTime

internal fun Employee.toEntity(): EmployeeEntity = EmployeeEntity(
    id = id,
    fullName = fullName,
    title = "",
    email = email,
    phone = phone,
    normalizedPhone = normalizedPhone,
    address = address,
    gender = gender.name,
    department = department.name,
    skills = Skill.encode(skills),
    employmentType = employmentType.name,
    isActive = if (isActive) 1L else 0L,
    joiningDate = joiningDate.atStartOfDayIn(TimeZone.UTC).toEpochMilliseconds(),
    salary = salary,
    profileImagePath = profileImagePath,
    resumePath = null,
    resumeName = resumeName,
    resumeSize = resumeSize,
    createdAt = createdAt,
)

internal fun EmployeeEntity.toDomain(): Employee = Employee(
    id = id,
    fullName = fullName,
    title = title,
    email = email,
    phone = phone,
    normalizedPhone = normalizedPhone,
    address = address,
    gender = Gender.fromKey(gender) ?: Gender.Other,
    department = Department.fromKey(department) ?: Department.Engineering,
    skills = Skill.decode(skills),
    employmentType = EmploymentType.fromKey(employmentType) ?: EmploymentType.FullTime,
    isActive = isActive == 1L,
    joiningDate = epochMillisToLocalDate(joiningDate),
    salary = salary,
    profileImagePath = profileImagePath,
    resumeName = resumeName,
    resumeSize = resumeSize,
    createdAt = createdAt,
)

private fun epochMillisToLocalDate(millis: Long): LocalDate =
    Instant.fromEpochMilliseconds(millis).toLocalDateTime(TimeZone.UTC).date
