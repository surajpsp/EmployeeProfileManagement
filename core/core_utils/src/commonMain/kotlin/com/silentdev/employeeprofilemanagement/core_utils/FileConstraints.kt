package com.silentdev.employeeprofilemanagement.core_utils

object FileConstraints {
    const val MAX_RESUME_BYTES: Long = 5L * 1024 * 1024
    val ALLOWED_RESUME_EXTENSIONS = setOf("pdf", "doc", "docx")

    fun isAllowedResume(fileName: String, sizeBytes: Long): String? {
        val ext = fileName.substringAfterLast('.', "").lowercase()
        return when {
            ext !in ALLOWED_RESUME_EXTENSIONS -> "Only PDF, DOC or DOCX allowed"
            sizeBytes > MAX_RESUME_BYTES -> "File must be 5MB or smaller"
            else -> null
        }
    }

    fun formatSize(bytes: Long): String = when {
        bytes >= 1024 * 1024 -> {
            val tenthsOfMb = bytes * 10 / (1024 * 1024)
            "${tenthsOfMb / 10}.${tenthsOfMb % 10} MB"
        }
        bytes >= 1024 -> "${bytes / 1024} KB"
        else -> "$bytes B"
    }
}
