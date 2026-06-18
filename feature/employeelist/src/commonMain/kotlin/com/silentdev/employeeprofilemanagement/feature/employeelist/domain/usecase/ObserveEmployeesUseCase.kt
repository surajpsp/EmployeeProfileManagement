package com.silentdev.employeeprofilemanagement.feature.employeelist.domain.usecase

import com.silentdev.employeeprofilemanagement.feature.employeelist.domain.model.Employee
import com.silentdev.employeeprofilemanagement.feature.employeelist.domain.repository.EmployeeRepository
import kotlinx.coroutines.flow.Flow

class ObserveEmployeesUseCase(private val repository: EmployeeRepository) {
    operator fun invoke(): Flow<List<Employee>> = repository.observeAll()
}

class DeleteEmployeeUseCase(private val repository: EmployeeRepository) {
    suspend operator fun invoke(id: String) = repository.delete(id)
}

/** Re-inserts a previously deleted employee (undo). Same id/createdAt → same list slot. */
class RestoreEmployeeUseCase(private val repository: EmployeeRepository) {
    suspend operator fun invoke(employee: Employee) = repository.add(employee)
}
