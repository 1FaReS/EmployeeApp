package com.company.directory.presentation.employeedetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.company.directory.domain.model.Employee
import com.company.directory.domain.usecase.GetEmployeeDetailUseCase
import com.company.directory.domain.usecase.ToggleFavoriteUseCase
import com.company.directory.presentation.common.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EmployeeDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getEmployeeDetailUseCase: GetEmployeeDetailUseCase,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase
) : ViewModel() {

    private val employeeId: String = savedStateHandle["employeeId"] ?: ""

    private val _uiState = MutableStateFlow<UiState<Employee>>(UiState.Loading)
    val uiState: StateFlow<UiState<Employee>> = _uiState.asStateFlow()

    init {
        loadEmployee()
    }

    fun loadEmployee() {
        viewModelScope.launch {
            getEmployeeDetailUseCase(employeeId)
                .onStart { _uiState.value = UiState.Loading }
                .catch { e -> _uiState.value = UiState.Error(e.message ?: "Failed to load employee") }
                .collect { employee ->
                    if (employee != null) {
                        _uiState.value = UiState.Success(employee)
                    } else {
                        _uiState.value = UiState.Error("Employee not found")
                    }
                }
        }
    }

    fun toggleFavorite() {
        viewModelScope.launch {
            toggleFavoriteUseCase(employeeId)
        }
    }
}
