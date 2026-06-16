package com.silentdev.employeeprofilemanagement.core_database

import android.content.Context
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import com.silentdev.employeeprofilemanagement.db.AppDatabase
import org.koin.core.module.Module
import org.koin.dsl.module

actual class DatabaseDriverFactory(private val context: Context) {
    actual fun createDriver(): SqlDriver =
        AndroidSqliteDriver(AppDatabase.Schema, context, "employee.db")
}

actual val platformDatabaseModule: Module = module {
    single { DatabaseDriverFactory(get()) }
}
