package com.silentdev.employeeprofilemanagement.feature.employeedetail.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.silentdev.employeeprofilemanagement.feature.employeedetail.domain.model.Employee
import com.silentdev.employeeprofilemanagement.feature.employeedetail.domain.usecase.GetEmployeeDetailUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface DetailUiState {
    data object Loading : DetailUiState
    data class Success(val employee: Employee) : DetailUiState
    data class Error(val message: String) : DetailUiState
}

class EmployeeDetailViewModel(
    private val getEmployee: GetEmployeeDetailUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow<DetailUiState>(DetailUiState.Loading)
    val state: StateFlow<DetailUiState> = _state.asStateFlow()

    fun load(id: String) {
        _state.value = DetailUiState.Loading
        viewModelScope.launch {
            val emp = runCatching { getEmployee(id) }.getOrNull()
            _state.value = emp?.let { DetailUiState.Success(it) } ?: DetailUiState.Error("Employee not found")
        }
    }
}
