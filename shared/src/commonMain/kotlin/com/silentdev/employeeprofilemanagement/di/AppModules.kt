package com.silentdev.employeeprofilemanagement.di

import com.silentdev.employeeprofilemanagement.core_database.coreDatabaseModules
import com.silentdev.employeeprofilemanagement.core_utils.AppDispatchers
import com.silentdev.employeeprofilemanagement.core_utils.DefaultAppDispatchers
import com.silentdev.employeeprofilemanagement.feature.deptsummary.di.deptSummaryModule
import com.silentdev.employeeprofilemanagement.feature.employeedetail.di.employeeDetailModule
import com.silentdev.employeeprofilemanagement.feature.employeeform.di.employeeFormModule
import com.silentdev.employeeprofilemanagement.feature.employeelist.di.employeeListModule
import com.silentdev.employeeprofilemanagement.feature.recentlyviewed.di.recentlyViewedModule
import com.silentdev.employeeprofilemanagement.feature.topearners.di.topEarnersModule
import com.silentdev.employeeprofilemanagement.SettingsViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

/** App-wide singletons shared across features. */
val coreModule: Module = module {
    single<AppDispatchers> { DefaultAppDispatchers() }
    viewModel { SettingsViewModel(get(), get()) }
}

/** All Koin modules: core + shared data + every feature + platform DB modules. */
fun appModules(): List<Module> = buildList {
    add(coreModule)
    add(employeeFormModule)
    add(employeeListModule)
    add(employeeDetailModule)
    add(topEarnersModule)
    add(deptSummaryModule)
    add(recentlyViewedModule)
    addAll(coreDatabaseModules)
}
