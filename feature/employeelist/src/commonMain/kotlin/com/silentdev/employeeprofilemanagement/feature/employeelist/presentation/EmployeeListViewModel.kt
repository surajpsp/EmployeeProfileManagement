package com.silentdev.employeeprofilemanagement.feature.employeelist.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.silentdev.employeeprofilemanagement.feature.employeelist.domain.model.Department
import com.silentdev.employeeprofilemanagement.feature.employeelist.domain.model.Employee
import com.silentdev.employeeprofilemanagement.feature.employeelist.domain.usecase.DeleteEmployeeUseCase
import com.silentdev.employeeprofilemanagement.feature.employeelist.domain.usecase.ObserveEmployeesUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class SortBy { NameAsc, SalaryDesc, RecentFirst }

data class EmployeeListUiState(
    val employees: List<Employee> = emptyList(),
    val query: String = "",
    val deptFilter: Department? = null,
    val sortBy: SortBy = SortBy.RecentFirst,
    val loading: Boolean = true,
    // Full-roster counts for the header (unaffected by the search/filter).
    val totalCount: Int = 0,
    val activeCount: Int = 0,
)

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class EmployeeListViewModel(
    observeEmployees: ObserveEmployeesUseCase,
    private val deleteEmployee: DeleteEmployeeUseCase,
) : ViewModel() {

    private val query = MutableStateFlow("")
    private val deptFilter = MutableStateFlow<Department?>(null)
    private val sortBy = MutableStateFlow(SortBy.RecentFirst)

    // search debounce 300ms; combine(search, filter, sort) per project plan.
    val state: StateFlow<EmployeeListUiState> =
        combine(
            observeEmployees(),
            query.debounce(300),
            deptFilter,
            sortBy,
        ) { all, q, dept, sort ->
            val filtered = all.asSequence()
                .filter { dept == null || it.department == dept }
                .filter { q.isBlank() || it.fullName.contains(q, true) || it.email.contains(q, true) }
                .toList()
            val sorted = when (sort) {
                SortBy.NameAsc -> filtered.sortedBy { it.fullName.lowercase() }
                SortBy.SalaryDesc -> filtered.sortedByDescending { it.salary }
                SortBy.RecentFirst -> filtered.sortedByDescending { it.createdAt }
            }
            EmployeeListUiState(
                employees = sorted,
                query = q,
                deptFilter = dept,
                sortBy = sort,
                loading = false,
                totalCount = all.size,
                activeCount = all.count { it.isActive },
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), EmployeeListUiState())

    private val _liveQuery = MutableStateFlow("")
    val liveQuery: StateFlow<String> = _liveQuery.asStateFlow()

    fun onQuery(q: String) { _liveQuery.value = q; query.value = q }
    fun onDeptFilter(d: Department?) { deptFilter.value = d }
    fun onSort(s: SortBy) { sortBy.value = s }
    fun onDelete(id: String) { viewModelScope.launch { deleteEmployee(id) } }
}
