package com.silentdev.employeeprofilemanagement.feature.deptsummary.domain.usecase

import com.silentdev.employeeprofilemanagement.feature.deptsummary.domain.model.Department
import com.silentdev.employeeprofilemanagement.feature.deptsummary.domain.model.Employee
import com.silentdev.employeeprofilemanagement.feature.deptsummary.domain.repository.EmployeeRepository
import kotlinx.coroutines.flow.Flow

class ObserveEmployeesUseCase(private val repository: EmployeeRepository) {
    operator fun invoke(): Flow<List<Employee>> = repository.observeAll()
}

data class DeptStat(
    val department: Department,
    val headcount: Int,
    val activeCount: Int,
    val avgSalary: Double,
)

/**
 * Aggregates employees by department: headcount, active count, average salary.
 * O(m) single pass + grouping. Sorted by headcount desc.
 */
class DeptSummaryUseCase {
    operator fun invoke(employees: List<Employee>): List<DeptStat> =
        employees.groupBy { it.department }
            .map { (dept, list) ->
                DeptStat(
                    department = dept,
                    headcount = list.size,
                    activeCount = list.count { it.isActive },
                    avgSalary = list.sumOf { it.salary } / list.size,
                )
            }
            .sortedByDescending { it.headcount }
}
