package com.silentdev.employeeprofilemanagement.core_koin

import org.koin.core.KoinApplication
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.dsl.KoinAppDeclaration

/**
 * Single entry point for starting Koin from both Android and iOS.
 * Feature and platform modules are passed in by the app layer so this core
 * module stays free of feature dependencies.
 */
fun initKoin(
    modules: List<Module>,
    appDeclaration: KoinAppDeclaration = {},
): KoinApplication = startKoin {
    appDeclaration()
    modules(modules)
}
