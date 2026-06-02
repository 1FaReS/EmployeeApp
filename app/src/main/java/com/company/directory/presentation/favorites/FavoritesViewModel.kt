package com.company.directory.presentation.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.company.directory.domain.model.Employee
import com.company.directory.domain.repository.EmployeeRepository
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
class FavoritesViewModel @Inject constructor(
    private val repository: EmployeeRepository,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<List<Employee>>>(UiState.Loading)
    val uiState: StateFlow<UiState<List<Employee>>> = _uiState.asStateFlow()

    init {
        loadFavorites()
    }

    fun loadFavorites() {
        viewModelScope.launch {
            repository.getFavoriteEmployees()
                .onStart { _uiState.value = UiState.Loading }
                .catch { e -> _uiState.value = UiState.Error(e.message ?: "Failed to load favorites") }
                .collect { favorites ->
                    _uiState.value = UiState.Success(favorites)
                }
        }
    }

    fun toggleFavorite(employeeId: String) {
        viewModelScope.launch {
            toggleFavoriteUseCase(employeeId)
        }
    }
}
