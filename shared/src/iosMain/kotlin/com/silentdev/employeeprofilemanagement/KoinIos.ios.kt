package com.silentdev.employeeprofilemanagement

import com.silentdev.employeeprofilemanagement.core_koin.initKoin
import com.silentdev.employeeprofilemanagement.di.appModules
import org.koin.core.KoinApplication

private val koinApplication: KoinApplication by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
    initKoin(modules = appModules())
}

/** Starts Koin once for the lifetime of the iOS process. */
fun initKoinIos() {
    koinApplication
}
