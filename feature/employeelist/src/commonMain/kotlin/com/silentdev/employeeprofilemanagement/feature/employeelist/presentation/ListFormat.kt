package com.silentdev.employeeprofilemanagement.feature.employeelist.presentation

import androidx.compose.ui.graphics.Color
import com.silentdev.employeeprofilemanagement.core_theme.CurrencyState
import kotlinx.datetime.LocalDate

/**
 * Warm + cool avatar palette (mirrors ui/data.jsx `AV`). A stable per-employee
 * colour keeps the same person the same colour across the list and recents.
 */
private val AVATAR_PALETTE = listOf(
    0xFFF2930D, 0xFF6366F1, 0xFFEC4899, 0xFF10B981, 0xFF9B3E20,
    0xFF3B82F6, 0xFF8B5CF6, 0xFFEF4444, 0xFF0EA5E9, 0xFFD97757,
).map { Color(it) }

/** Deterministic avatar colour. Seeded ids ("emp_seed_3") map by their index. */
fun avatarColor(id: String): Color {
    val seedIndex = id.removePrefix("emp_seed_").toIntOrNull()?.minus(1)
    val idx = seedIndex ?: (id.hashCode().mod(AVATAR_PALETTE.size))
    return AVATAR_PALETTE[idx.mod(AVATAR_PALETTE.size)]
}

/** Short Indian-grouped amount: 34L, 29.5L, 1.2 Cr (mirrors ui/data.jsx `shortINR`). */
fun shortINR(n: Double): String {
    val s = CurrencyState.symbol
    return when {
        n >= 10_000_000 -> s + trimZeros((n / 10_000_000), 2) + " Cr"
        n >= 100_000 -> s + trimZeros((n / 100_000), 1) + "L"
        else -> s + n.toLong().toString()
    }
}

private fun trimZeros(value: Double, decimals: Int): String {
    val factor = if (decimals == 2) 100.0 else 10.0
    val rounded = kotlin.math.round(value * factor) / factor
    return if (rounded == rounded.toLong().toDouble()) rounded.toLong().toString()
    else rounded.toString().trimEnd('0').trimEnd('.')
}

private val MONTHS = listOf(
    "Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec",
)

/** "Mar 2018" — month + year, as shown on the list card. */
fun monthYear(date: LocalDate): String = "${MONTHS[date.monthNumber - 1]} ${date.year}"
