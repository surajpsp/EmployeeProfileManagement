package com.silentdev.employeeprofilemanagement.feature.employeeform.di

import com.silentdev.employeeprofilemanagement.feature.employeeform.data.EmployeeRepositoryImpl
import com.silentdev.employeeprofilemanagement.feature.employeeform.domain.repository.EmployeeRepository
import com.silentdev.employeeprofilemanagement.feature.employeeform.domain.usecase.GetDuplicateIndexUseCase
import com.silentdev.employeeprofilemanagement.feature.employeeform.domain.usecase.GetEmployeeUseCase
import com.silentdev.employeeprofilemanagement.feature.employeeform.domain.usecase.SaveEmployeeUseCase
import com.silentdev.employeeprofilemanagement.feature.employeeform.presentation.form.EmployeeFormViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val employeeFormModule: Module = module {
    single<EmployeeRepository> { EmployeeRepositoryImpl(get(), get()) }
    factory { SaveEmployeeUseCase(get()) }
    factory { GetDuplicateIndexUseCase(get()) }
    factory { GetEmployeeUseCase(get()) }
    viewModel { EmployeeFormViewModel(get(), get(), get()) }
}
