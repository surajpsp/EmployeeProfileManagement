package com.silentdev.employeeprofilemanagement

import com.silentdev.employeeprofilemanagement.core_koin.initKoin
import com.silentdev.employeeprofilemanagement.di.appModules

/** Call once from the iOS app on launch before showing the Compose view. */
fun initKoinIos() {
    initKoin(modules = appModules())
}
