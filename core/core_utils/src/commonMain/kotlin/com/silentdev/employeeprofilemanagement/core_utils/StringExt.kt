package com.silentdev.employeeprofilemanagement.core_utils

/** Two-letter initials for avatar fallbacks ("John Doe" -> "JD"). */
fun String.initials(): String {
    val parts = trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
    return when {
        parts.isEmpty() -> "?"
        parts.size == 1 -> parts[0].take(2).uppercase()
        else -> (parts.first().take(1) + parts.last().take(1)).uppercase()
    }
}

fun String.normalizedEmail(): String = trim().lowercase()
