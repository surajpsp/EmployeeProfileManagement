package com.silentdev.employeeprofilemanagement.core_database

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.native.NativeSqliteDriver
import com.silentdev.employeeprofilemanagement.db.AppDatabase
import org.koin.core.module.Module
import org.koin.dsl.module

actual class DatabaseDriverFactory {
    actual fun createDriver(): SqlDriver =
        NativeSqliteDriver(AppDatabase.Schema, "employee.db")
}

actual val platformDatabaseModule: Module = module {
    single { DatabaseDriverFactory() }
}
