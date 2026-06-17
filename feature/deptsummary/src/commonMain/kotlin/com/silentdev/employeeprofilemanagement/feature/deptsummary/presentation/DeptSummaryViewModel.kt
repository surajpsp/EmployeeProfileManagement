package com.silentdev.employeeprofilemanagement.feature.deptsummary.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.silentdev.employeeprofilemanagement.feature.deptsummary.domain.usecase.DeptStat
import com.silentdev.employeeprofilemanagement.feature.deptsummary.domain.usecase.DeptSummaryUseCase
import com.silentdev.employeeprofilemanagement.feature.deptsummary.domain.usecase.ObserveEmployeesUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class DeptSummaryViewModel(
    observeEmployees: ObserveEmployeesUseCase,
    deptSummary: DeptSummaryUseCase,
) : ViewModel() {

    val state: StateFlow<List<DeptStat>> =
        observeEmployees().map { deptSummary(it) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}
