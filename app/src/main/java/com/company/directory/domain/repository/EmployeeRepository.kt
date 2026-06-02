package com.company.directory.domain.repository

import com.company.directory.domain.model.Employee
import kotlinx.coroutines.flow.Flow

interface EmployeeRepository {
    fun getEmployees(): Flow<List<Employee>>
    fun getEmployeeById(id: String): Flow<Employee?>
    fun searchEmployees(query: String): Flow<List<Employee>>
    fun getFavoriteEmployees(): Flow<List<Employee>>
    suspend fun toggleFavorite(id: String)
    suspend fun syncEmployees(): Result<Unit>
    fun getSyncStatus(): Flow<SyncStatus>
}

enum class SyncStatus {
    SYNCED, SYNCING, OFFLINE, ERROR
}
