package com.silentdev.employeeprofilemanagement.feature.employeedetail.domain.usecase

import com.silentdev.employeeprofilemanagement.feature.employeedetail.domain.model.Employee
import com.silentdev.employeeprofilemanagement.feature.employeedetail.domain.repository.EmployeeRepository

class GetEmployeeDetailUseCase(private val repository: EmployeeRepository) {
    suspend operator fun invoke(id: String): Employee? = repository.getById(id)
}
