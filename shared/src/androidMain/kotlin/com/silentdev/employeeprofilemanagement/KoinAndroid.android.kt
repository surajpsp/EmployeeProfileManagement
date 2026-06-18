package com.silentdev.employeeprofilemanagement

import android.content.Context
import com.silentdev.employeeprofilemanagement.core_camera.initImageStore
import com.silentdev.employeeprofilemanagement.core_koin.initKoin
import com.silentdev.employeeprofilemanagement.di.appModules
import org.koin.dsl.module

/** Starts Koin on Android, binding the application Context for the DB driver. */
fun initKoinAndroid(context: Context) {
    initImageStore(context)
    initKoin(
        modules = appModules() + module { single<Context> { context.applicationContext } },
    )
}
