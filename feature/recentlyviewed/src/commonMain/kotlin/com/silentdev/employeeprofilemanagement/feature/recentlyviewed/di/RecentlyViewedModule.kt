package com.silentdev.employeeprofilemanagement.feature.recentlyviewed.di

import com.silentdev.employeeprofilemanagement.feature.recentlyviewed.domain.RecentlyViewedStore
import com.silentdev.employeeprofilemanagement.feature.recentlyviewed.presentation.RecentlyViewedViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val recentlyViewedModule: Module = module {
    single { RecentlyViewedStore() }
    viewModel { RecentlyViewedViewModel(get()) }
}
