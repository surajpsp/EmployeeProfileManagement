package com.silentdev.employeeprofilemanagement.core_utils

import kotlinx.datetime.LocalDate

/**
 * Field validators returning a human-readable error, or null when the value is valid.
 * Pure functions so they are covered directly by commonTest.
 */
object Validators {

    private val emailRegex =
        Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun fullName(value: String): String? = when {
        value.trim().length < 3 -> "Name must be at least 3 characters"
        else -> null
    }

    fun email(value: String): String? = when {
        value.isBlank() -> "Email is required"
        !emailRegex.matches(value.trim()) -> "Enter a valid email"
        else -> null
    }

    fun phone(value: String): String? {
        val digits = PhoneNormalizer.normalize(value)
        return when {
            digits.isEmpty() -> "Phone is required"
            !digits.all { it.isDigit() } -> "Phone must contain digits only"
            digits.length != 10 -> "Phone must be 10 digits"
            else -> null
        }
    }

    fun address(value: String): String? = when {
        value.trim().length < 6 -> "Address must be at least 6 characters"
        else -> null
    }

    fun salary(value: String): String? {
        val amount = value.trim().toDoubleOrNull()
        return when {
            amount == null -> "Enter a valid amount"
            amount <= 0.0 -> "Salary must be greater than zero"
            else -> null
        }
    }

    fun joiningDate(date: LocalDate?, today: LocalDate): String? = when {
        date == null -> "Joining date is required"
        date > today -> "Joining date cannot be in the future"
        else -> null
    }

    fun requiredSelection(value: String?, field: String): String? =
        if (value.isNullOrBlank()) "$field is required" else null

    fun skills(selected: Collection<*>): String? =
        if (selected.isEmpty()) "Select at least one skill" else null
}
