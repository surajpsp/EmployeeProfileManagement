package com.silentdev.employeeprofilemanagement.feature.employeeform.domain.usecase

import com.silentdev.employeeprofilemanagement.feature.employeeform.domain.model.Employee
import com.silentdev.employeeprofilemanagement.feature.employeeform.domain.repository.EmployeeRepository

class SaveEmployeeUseCase(private val repository: EmployeeRepository) {
    suspend operator fun invoke(employee: Employee) = repository.add(employee)
}

class GetDuplicateIndexUseCase(private val repository: EmployeeRepository) {
    suspend operator fun invoke(excludeId: String? = null) = repository.duplicateIndex(excludeId)
}

class GetEmployeeUseCase(private val repository: EmployeeRepository) {
    suspend operator fun invoke(id: String): Employee? = repository.getById(id)
}
