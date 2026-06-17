package com.silentdev.employeeprofilemanagement.feature.recentlyviewed.presentation

import androidx.lifecycle.ViewModel
import com.silentdev.employeeprofilemanagement.feature.recentlyviewed.domain.RecentItem
import com.silentdev.employeeprofilemanagement.feature.recentlyviewed.domain.RecentlyViewedStore
import kotlinx.coroutines.flow.StateFlow

class RecentlyViewedViewModel(
    private val store: RecentlyViewedStore,
) : ViewModel() {
    val items: StateFlow<List<RecentItem>> = store.items
    fun record(item: RecentItem) = store.record(item)
}
