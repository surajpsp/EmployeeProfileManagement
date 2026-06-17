package com.silentdev.employeeprofilemanagement.feature.topearners.di

import com.silentdev.employeeprofilemanagement.feature.topearners.data.EmployeeRepositoryImpl
import com.silentdev.employeeprofilemanagement.feature.topearners.domain.repository.EmployeeRepository
import com.silentdev.employeeprofilemanagement.feature.topearners.domain.usecase.ObserveEmployeesUseCase
import com.silentdev.employeeprofilemanagement.feature.topearners.domain.usecase.TopEarnersUseCase
import com.silentdev.employeeprofilemanagement.feature.topearners.presentation.TopEarnersViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val topEarnersModule: Module = module {
    single<EmployeeRepository> { EmployeeRepositoryImpl(get(), get()) }
    factory { ObserveEmployeesUseCase(get()) }
    factory { TopEarnersUseCase() }
    viewModel { TopEarnersViewModel(get(), get()) }
}
