package com.silentdev.employeeprofilemanagement.feature.employeedetail.domain.repository

import com.silentdev.employeeprofilemanagement.feature.employeedetail.domain.model.Employee
import kotlinx.coroutines.flow.Flow

/**
 * Pre-built sets of existing emails + normalized phones for O(1) average
 * duplicate detection while the user types (DSA: HashSet x2).
 */
class DuplicateIndex(
    private val emails: Set<String>,
    private val normalizedPhones: Set<String>,
) {
    /** O(1) avg. `email` must already be lowercased/trimmed. */
    fun hasEmail(email: String): Boolean = email in emails

    /** O(1) avg. `normalizedPhone` must already be normalized. */
    fun hasPhone(normalizedPhone: String): Boolean = normalizedPhone in normalizedPhones

    companion object {
        val EMPTY = DuplicateIndex(emptySet(), emptySet())
    }
}

/** Single source of truth for employee data, shared by every feature module. */
interface EmployeeRepository {
    fun observeAll(): Flow<List<Employee>>
    suspend fun getById(id: String): Employee?
    suspend fun add(employee: Employee)
    suspend fun delete(id: String)

    /** Snapshot of existing emails + phones for duplicate checks. */
    suspend fun duplicateIndex(excludeId: String? = null): DuplicateIndex
}
