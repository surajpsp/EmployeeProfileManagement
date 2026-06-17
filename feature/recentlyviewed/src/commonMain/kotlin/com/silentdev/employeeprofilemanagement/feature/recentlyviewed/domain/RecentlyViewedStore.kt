package com.silentdev.employeeprofilemanagement.feature.recentlyviewed.domain

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class RecentItem(val id: String, val name: String, val deptColorHex: Long)

/**
 * Session-scoped recently-viewed stack backed by [ArrayDeque] (most-recent first),
 * deduped, capped at [MAX]. push/read are O(1) amortized (remove-existing is O(k≤10)).
 * Bound as a Koin singleton so it survives navigation within a session.
 */
class RecentlyViewedStore {
    private val deque = ArrayDeque<RecentItem>()
    private val _items = MutableStateFlow<List<RecentItem>>(emptyList())
    val items: StateFlow<List<RecentItem>> = _items.asStateFlow()

    fun record(item: RecentItem) {
        deque.removeAll { it.id == item.id }
        deque.addFirst(item)
        while (deque.size > MAX) deque.removeLast()
        _items.value = deque.toList()
    }

    companion object { const val MAX = 10 }
}
