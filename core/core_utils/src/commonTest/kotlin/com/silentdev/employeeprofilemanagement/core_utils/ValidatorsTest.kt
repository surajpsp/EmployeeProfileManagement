package com.silentdev.employeeprofilemanagement.core_utils

import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class ValidatorsTest {

    @Test
    fun fullName_rejects_under_three_chars() {
        assertNotNull(Validators.fullName("ab"))
        assertNull(Validators.fullName("Ann"))
    }

    @Test
    fun email_rejects_invalid_format() {
        assertNotNull(Validators.email("not-an-email"))
        assertNull(Validators.email("user@example.com"))
    }

    @Test
    fun phone_rejects_non_numeric_and_wrong_length() {
        assertNotNull(Validators.phone("12345"))
        assertNotNull(Validators.phone("98765abcde"))
        assertNull(Validators.phone("+91 98765 43210"))
    }

    @Test
    fun salary_rejects_zero_and_negative() {
        assertNotNull(Validators.salary("0"))
        assertNotNull(Validators.salary("-100"))
        assertNull(Validators.salary("45000"))
    }

    @Test
    fun joiningDate_rejects_future() {
        val today = LocalDate(2026, 6, 16)
        assertNotNull(Validators.joiningDate(LocalDate(2026, 6, 17), today))
        assertNull(Validators.joiningDate(LocalDate(2026, 6, 16), today))
    }

    @Test
    fun address_rejects_too_short() {
        assertNotNull(Validators.address("home"))
        assertNull(Validators.address("12 Main Street"))
    }
}
