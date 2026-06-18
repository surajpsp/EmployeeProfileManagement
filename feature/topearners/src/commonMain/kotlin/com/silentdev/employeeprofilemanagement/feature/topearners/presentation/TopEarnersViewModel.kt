package com.silentdev.employeeprofilemanagement.feature.topearners.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.silentdev.employeeprofilemanagement.feature.topearners.domain.model.Employee
import com.silentdev.employeeprofilemanagement.feature.topearners.domain.usecase.ObserveEmployeesUseCase
import com.silentdev.employeeprofilemanagement.feature.topearners.domain.usecase.TopEarnersUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class TopEarnersUiState(
    val n: Int = 5,
    val earners: List<Employee> = emptyList(),
    val total: Int = 0,
)

class TopEarnersViewModel(
    observeEmployees: ObserveEmployeesUseCase,
    topEarners: TopEarnersUseCase,
) : ViewModel() {

    private val n = MutableStateFlow(5)

    val state: StateFlow<TopEarnersUiState> =
        combine(observeEmployees(), n) { all, count ->
            TopEarnersUiState(count, topEarners(all, count), all.size)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), TopEarnersUiState())

    fun increment() { n.value = (n.value + 1).coerceAtMost(20) }
    fun decrement() { n.value = (n.value - 1).coerceAtLeast(1) }
}
