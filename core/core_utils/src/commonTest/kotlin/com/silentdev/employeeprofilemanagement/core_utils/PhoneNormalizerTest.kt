package com.silentdev.employeeprofilemanagement.core_utils

import kotlin.test.Test
import kotlin.test.assertEquals

class PhoneNormalizerTest {

    @Test
    fun strips_plus_91_prefix() {
        assertEquals("9876543210", PhoneNormalizer.normalize("+91 9876543210"))
    }

    @Test
    fun strips_spaces_dashes_parentheses() {
        assertEquals("9876543210", PhoneNormalizer.normalize("(987) 654-3210"))
    }

    @Test
    fun strips_leading_zero() {
        assertEquals("9876543210", PhoneNormalizer.normalize("09876543210"))
    }
}
