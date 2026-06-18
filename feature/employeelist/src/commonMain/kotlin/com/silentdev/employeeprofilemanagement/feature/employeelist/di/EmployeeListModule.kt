package com.silentdev.employeeprofilemanagement.feature.employeelist.di

import com.silentdev.employeeprofilemanagement.feature.employeelist.data.EmployeeRepositoryImpl
import com.silentdev.employeeprofilemanagement.feature.employeelist.domain.repository.EmployeeRepository
import com.silentdev.employeeprofilemanagement.feature.employeelist.domain.usecase.DeleteEmployeeUseCase
import com.silentdev.employeeprofilemanagement.feature.employeelist.domain.usecase.ObserveEmployeesUseCase
import com.silentdev.employeeprofilemanagement.feature.employeelist.domain.usecase.RestoreEmployeeUseCase
import com.silentdev.employeeprofilemanagement.feature.employeelist.presentation.EmployeeListViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val employeeListModule: Module = module {
    single<EmployeeRepository> { EmployeeRepositoryImpl(get(), get()) }
    factory { ObserveEmployeesUseCase(get()) }
    factory { DeleteEmployeeUseCase(get()) }
    factory { RestoreEmployeeUseCase(get()) }
    viewModel { EmployeeListViewModel(get(), get(), get()) }
}
