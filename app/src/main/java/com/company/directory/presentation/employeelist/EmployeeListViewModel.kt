package com.company.directory.presentation.employeelist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.company.directory.domain.model.Employee
import com.company.directory.domain.repository.EmployeeRepository
import com.company.directory.domain.repository.SyncStatus
import com.company.directory.domain.usecase.GetEmployeesUseCase
import com.company.directory.domain.usecase.SyncEmployeesUseCase
import com.company.directory.domain.usecase.ToggleFavoriteUseCase
import com.company.directory.presentation.common.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EmployeeListViewModel @Inject constructor(
    private val getEmployeesUseCase: GetEmployeesUseCase,
    private val syncEmployeesUseCase: SyncEmployeesUseCase,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase,
    private val repository: EmployeeRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<List<Employee>>>(UiState.Loading)
    val uiState: StateFlow<UiState<List<Employee>>> = _uiState.asStateFlow()

    val syncStatus: StateFlow<SyncStatus> = repository.getSyncStatus()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = SyncStatus.SYNCED
        )

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val _lastSyncedAtMillis = MutableStateFlow<Long?>(null)
    val lastSyncedAtMillis: StateFlow<Long?> = _lastSyncedAtMillis.asStateFlow()

    init {
        loadEmployees()
        sync()
    }

    fun loadEmployees() {
        viewModelScope.launch {
            getEmployeesUseCase()
                .onStart { _uiState.value = UiState.Loading }
                .catch { e -> _uiState.value = UiState.Error(e.message ?: "Failed to load employees") }
                .collect { employees ->
                    _uiState.value = UiState.Success(employees)
                }
        }
    }

    fun sync() {
        viewModelScope.launch {
            _isRefreshing.value = true
            try {
                val result = try {
                    syncEmployeesUseCase()
                } catch (e: Exception) {
                    Result.failure(e)
                }
                if (result.isSuccess) {
                    _lastSyncedAtMillis.value = System.currentTimeMillis()
                }
            } finally {
                _isRefreshing.value = false
            }
        }
    }

    fun toggleFavorite(employeeId: String) {
        viewModelScope.launch {
            toggleFavoriteUseCase(employeeId)
        }
    }
}
