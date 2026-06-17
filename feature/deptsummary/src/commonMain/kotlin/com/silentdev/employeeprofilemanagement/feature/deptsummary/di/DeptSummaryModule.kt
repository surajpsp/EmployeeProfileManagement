package com.silentdev.employeeprofilemanagement.feature.deptsummary.di

import com.silentdev.employeeprofilemanagement.feature.deptsummary.data.EmployeeRepositoryImpl
import com.silentdev.employeeprofilemanagement.feature.deptsummary.domain.repository.EmployeeRepository
import com.silentdev.employeeprofilemanagement.feature.deptsummary.domain.usecase.DeptSummaryUseCase
import com.silentdev.employeeprofilemanagement.feature.deptsummary.domain.usecase.ObserveEmployeesUseCase
import com.silentdev.employeeprofilemanagement.feature.deptsummary.presentation.DeptSummaryViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val deptSummaryModule: Module = module {
    single<EmployeeRepository> { EmployeeRepositoryImpl(get(), get()) }
    factory { ObserveEmployeesUseCase(get()) }
    factory { DeptSummaryUseCase() }
    viewModel { DeptSummaryViewModel(get(), get()) }
}
