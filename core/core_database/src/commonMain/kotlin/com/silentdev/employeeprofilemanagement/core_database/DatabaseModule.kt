package com.silentdev.employeeprofilemanagement.core_database

import com.silentdev.employeeprofilemanagement.db.AppDatabase
import org.koin.core.module.Module
import org.koin.dsl.module

expect val platformDatabaseModule: Module

val databaseModule: Module = module {
    single {
        AppDatabase(get<DatabaseDriverFactory>().createDriver())
            .also { EmployeeSeeder.seedIfEmpty(it) }
    }
}

val coreDatabaseModules: List<Module>
    get() = listOf(platformDatabaseModule, databaseModule)
