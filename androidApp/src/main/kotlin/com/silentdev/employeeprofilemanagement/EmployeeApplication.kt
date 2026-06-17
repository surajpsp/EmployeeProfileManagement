package com.silentdev.employeeprofilemanagement

import android.app.Application

class EmployeeApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoinAndroid(this)
    }
}
