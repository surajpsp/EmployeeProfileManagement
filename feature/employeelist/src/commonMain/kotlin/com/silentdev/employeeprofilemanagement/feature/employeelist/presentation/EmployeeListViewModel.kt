package com.silentdev.employeeprofilemanagement.feature.employeelist.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.silentdev.employeeprofilemanagement.feature.employeelist.domain.model.Department
import com.silentdev.employeeprofilemanagement.feature.employeelist.domain.model.Employee
import com.silentdev.employeeprofilemanagement.feature.employeelist.domain.model.EmploymentType
import com.silentdev.employeeprofilemanagement.feature.employeelist.domain.usecase.DeleteEmployeeUseCase
import com.silentdev.employeeprofilemanagement.feature.employeelist.domain.usecase.ObserveEmployeesUseCase
import com.silentdev.employeeprofilemanagement.feature.employeelist.domain.usecase.RestoreEmployeeUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Sort options shown in the Sort bottom sheet (mirrors ui/sheets.jsx SortSheet). */
enum class SortBy(val label: String) {
    NameAsc("Name · A–Z"),
    NameDesc("Name · Z–A"),
    DateNewest("Date · Newest first"),
    DateOldest("Date · Oldest first"),
    SalaryHigh("Salary · High to Low"),
    SalaryLow("Salary · Low to High"),
}

/**
 * Multi-criteria roster filter (mirrors ui/sheets.jsx FilterSheet). Empty group = no
 * constraint for that group. [activeStates] holds Booleans (true = Active).
 */
data class EmployeeFilter(
    val departments: Set<Department> = emptySet(),
    val activeStates: Set<Boolean> = emptySet(),
    val types: Set<EmploymentType> = emptySet(),
) {
    val activeGroups: Int
        get() = listOf(departments.isNotEmpty(), activeStates.isNotEmpty(), types.isNotEmpty()).count { it }

    fun matches(e: Employee): Boolean =
        (departments.isEmpty() || e.department in departments) &&
            (activeStates.isEmpty() || e.isActive in activeStates) &&
            (types.isEmpty() || e.employmentType in types)
}

data class EmployeeListUiState(
    val employees: List<Employee> = emptyList(),
    val allEmployees: List<Employee> = emptyList(),
    val query: String = "",
    val filter: EmployeeFilter = EmployeeFilter(),
    val sortBy: SortBy = SortBy.DateNewest,
    val loading: Boolean = true,
    // Full-roster counts for the header (unaffected by the search/filter).
    val totalCount: Int = 0,
    val activeCount: Int = 0,
)

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class EmployeeListViewModel(
    observeEmployees: ObserveEmployeesUseCase,
    private val deleteEmployee: DeleteEmployeeUseCase,
    private val restoreEmployee: RestoreEmployeeUseCase,
) : ViewModel() {

    companion object {
        const val UNDO_WINDOW_MS = 6000L
    }

    private val query = MutableStateFlow("")
    private val filter = MutableStateFlow(EmployeeFilter())
    private val sortBy = MutableStateFlow(SortBy.DateNewest)

    // search debounce 300ms; combine(search, filter, sort) per project plan.
    val state: StateFlow<EmployeeListUiState> =
        combine(
            observeEmployees(),
            query.debounce(300),
            filter,
            sortBy,
        ) { all, q, flt, sort ->
            val filtered = all.asSequence()
                .filter { flt.matches(it) }
                .filter { q.isBlank() || it.fullName.contains(q, true) || it.email.contains(q, true) }
                .toList()
            val sorted = when (sort) {
                SortBy.NameAsc -> filtered.sortedBy { it.fullName.lowercase() }
                SortBy.NameDesc -> filtered.sortedByDescending { it.fullName.lowercase() }
                SortBy.DateNewest -> filtered.sortedByDescending { it.createdAt }
                SortBy.DateOldest -> filtered.sortedBy { it.createdAt }
                SortBy.SalaryHigh -> filtered.sortedByDescending { it.salary }
                SortBy.SalaryLow -> filtered.sortedBy { it.salary }
            }
            EmployeeListUiState(
                employees = sorted,
                allEmployees = all,
                query = q,
                filter = flt,
                sortBy = sort,
                loading = false,
                totalCount = all.size,
                activeCount = all.count { it.isActive },
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), EmployeeListUiState())

    private val _liveQuery = MutableStateFlow("")
    val liveQuery: StateFlow<String> = _liveQuery.asStateFlow()

    // Just-deleted employee held for the undo window (drives the undo snackbar).
    private val _undoTarget = MutableStateFlow<Employee?>(null)
    val undoTarget: StateFlow<Employee?> = _undoTarget.asStateFlow()
    private var undoJob: Job? = null

    fun onQuery(q: String) { _liveQuery.value = q; query.value = q }
    fun onApplyFilter(f: EmployeeFilter) { filter.value = f }
    fun onClearFilter() { filter.value = EmployeeFilter() }
    fun onSort(s: SortBy) { sortBy.value = s }

    /** Delete now, but keep the row for [UNDO_WINDOW_MS] so the user can undo. */
    fun deleteWithUndo(employee: Employee) {
        undoJob?.cancel()
        _undoTarget.value = employee
        viewModelScope.launch {
            deleteEmployee(employee.id)
        }
        undoJob = viewModelScope.launch {
            delay(UNDO_WINDOW_MS)
            _undoTarget.value = null
        }
    }

    fun undoDelete() {
        val e = _undoTarget.value ?: return
        undoJob?.cancel()
        _undoTarget.value = null
        viewModelScope.launch { restoreEmployee(e) }
    }

    fun dismissUndo() {
        undoJob?.cancel()
        _undoTarget.value = null
    }
}
