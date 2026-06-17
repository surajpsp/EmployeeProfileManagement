package com.silentdev.employeeprofilemanagement.feature.employeedetail.di

import com.silentdev.employeeprofilemanagement.feature.employeedetail.data.EmployeeRepositoryImpl
import com.silentdev.employeeprofilemanagement.feature.employeedetail.domain.repository.EmployeeRepository
import com.silentdev.employeeprofilemanagement.feature.employeedetail.domain.usecase.GetEmployeeDetailUseCase
import com.silentdev.employeeprofilemanagement.feature.employeedetail.presentation.EmployeeDetailViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val employeeDetailModule: Module = module {
    single<EmployeeRepository> { EmployeeRepositoryImpl(get(), get()) }
    factory { GetEmployeeDetailUseCase(get()) }
    viewModel { EmployeeDetailViewModel(get()) }
}
