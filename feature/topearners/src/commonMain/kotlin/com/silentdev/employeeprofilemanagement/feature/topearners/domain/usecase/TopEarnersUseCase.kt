package com.silentdev.employeeprofilemanagement.feature.topearners.domain.usecase

import com.silentdev.employeeprofilemanagement.feature.topearners.domain.model.Employee
import com.silentdev.employeeprofilemanagement.feature.topearners.domain.repository.EmployeeRepository
import kotlinx.coroutines.flow.Flow

class ObserveEmployeesUseCase(private val repository: EmployeeRepository) {
    operator fun invoke(): Flow<List<Employee>> = repository.observeAll()
}

/**
 * Top-N earners via a bounded **min-heap** of size n (kept in an ArrayList,
 * no java.util in commonMain). Each insert is O(log n); scanning m employees is
 * O(m log n) time, O(n) space. Result is returned sorted by salary descending.
 */
class TopEarnersUseCase {
    operator fun invoke(employees: List<Employee>, n: Int): List<Employee> {
        if (n <= 0 || employees.isEmpty()) return emptyList()
        val heap = MinHeap(n)
        for (e in employees) heap.offer(e)
        return heap.drainSortedDesc()
    }
}

/** Fixed-capacity min-heap on employee salary; root = smallest salary kept so far. */
private class MinHeap(private val capacity: Int) {
    private val data = ArrayList<Employee>(capacity)

    fun offer(e: Employee) {
        if (data.size < capacity) {
            data.add(e)
            siftUp(data.size - 1)
        } else if (e.salary > data[0].salary) {
            data[0] = e
            siftDown(0)
        }
    }

    fun drainSortedDesc(): List<Employee> = data.sortedByDescending { it.salary }

    private fun siftUp(start: Int) {
        var i = start
        while (i > 0) {
            val parent = (i - 1) / 2
            if (data[i].salary < data[parent].salary) {
                swap(i, parent); i = parent
            } else break
        }
    }

    private fun siftDown(start: Int) {
        var i = start
        val size = data.size
        while (true) {
            val l = 2 * i + 1
            val r = 2 * i + 2
            var smallest = i
            if (l < size && data[l].salary < data[smallest].salary) smallest = l
            if (r < size && data[r].salary < data[smallest].salary) smallest = r
            if (smallest == i) break
            swap(i, smallest); i = smallest
        }
    }

    private fun swap(a: Int, b: Int) {
        val t = data[a]; data[a] = data[b]; data[b] = t
    }
}
