package com.silentdev.employeeprofilemanagement.core_utils

object PhoneNormalizer {

    private val separators = Regex("[\\s()\\-+]")

    /**
     * Strips separators (spaces, parentheses, dashes, plus) and leading country/trunk
     * prefixes so two numbers entered in different formats compare equal.
     *
     * Time O(L), L = input length. Space O(L).
     */
    fun normalize(raw: String): String =
        raw.replace(separators, "")
            .removePrefix("91")
            .removePrefix("0")
}
