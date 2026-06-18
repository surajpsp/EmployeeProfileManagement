package com.silentdev.employeeprofilemanagement.feature.employeedetail.data

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.silentdev.employeeprofilemanagement.core_utils.AppDispatchers
import com.silentdev.employeeprofilemanagement.db.AppDatabase
import com.silentdev.employeeprofilemanagement.feature.employeedetail.domain.model.Employee
import com.silentdev.employeeprofilemanagement.feature.employeedetail.domain.repository.DuplicateIndex
import com.silentdev.employeeprofilemanagement.feature.employeedetail.domain.repository.EmployeeRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class EmployeeRepositoryImpl(
    private val db: AppDatabase,
    private val dispatchers: AppDispatchers,
) : EmployeeRepository {

    private val queries get() = db.employeeQueries

    override fun observeAll(): Flow<List<Employee>> =
        queries.selectAll().asFlow().mapToList(dispatchers.io).map { rows -> rows.map { it.toDomain() } }

    override suspend fun getById(id: String): Employee? = withContext(dispatchers.io) {
        queries.selectById(id).executeAsOneOrNull()?.toDomain()
    }

    override suspend fun add(employee: Employee) = withContext(dispatchers.io) {
        val e = employee.toEntity()
        queries.upsert(
            id = e.id,
            fullName = e.fullName,
            title = e.title,
            email = e.email,
            phone = e.phone,
            normalizedPhone = e.normalizedPhone,
            address = e.address,
            gender = e.gender,
            department = e.department,
            skills = e.skills,
            employmentType = e.employmentType,
            isActive = e.isActive,
            joiningDate = e.joiningDate,
            salary = e.salary,
            profileImagePath = e.profileImagePath,
            resumePath = e.resumePath,
            resumeName = e.resumeName,
            resumeSize = e.resumeSize,
            createdAt = e.createdAt,
        )
        Unit
    }

    override suspend fun delete(id: String) = withContext(dispatchers.io) {
        queries.deleteById(id)
        Unit
    }

    override suspend fun duplicateIndex(excludeId: String?): DuplicateIndex = withContext(dispatchers.io) {
        val rows = queries.selectEmailsAndPhones().executeAsList()
        // DSA: two HashSets give O(1) avg membership checks while the user types.
        val emails = HashSet<String>(rows.size)
        val phones = HashSet<String>(rows.size)
        for (row in rows) {
            emails += row.email
            phones += row.normalizedPhone
        }
        DuplicateIndex(emails, phones)
    }
}
