package com.company.directory.presentation.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.company.directory.domain.model.Employee
import com.company.directory.domain.usecase.SearchEmployeesUseCase
import com.company.directory.domain.usecase.ToggleFavoriteUseCase
import com.company.directory.presentation.common.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val searchEmployeesUseCase: SearchEmployeesUseCase,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<List<Employee>>>(UiState.Success(emptyList()))
    val uiState: StateFlow<UiState<List<Employee>>> = _uiState.asStateFlow()

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private var searchJob: Job? = null

    fun onQueryChanged(newQuery: String) {
        _query.value = newQuery
        searchJob?.cancel()
        if (newQuery.isBlank()) {
            _uiState.value = UiState.Success(emptyList())
            return
        }
        searchJob = viewModelScope.launch {
            delay(300)
            searchEmployeesUseCase(newQuery)
                .onStart { _uiState.value = UiState.Loading }
                .catch { e -> _uiState.value = UiState.Error(e.message ?: "Search failed") }
                .collect { results ->
                    _uiState.value = UiState.Success(results)
            }
        }
    }

    fun toggleFavorite(employeeId: String) {
        viewModelScope.launch {
            toggleFavoriteUseCase(employeeId)
        }
    }
}
