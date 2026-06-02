package com.company.directory.data.repository

import com.company.directory.data.local.dao.EmployeeDao
import com.company.directory.data.mapper.EmployeeMapper
import com.company.directory.data.remote.EmployeeApi
import com.company.directory.domain.model.Employee
import com.company.directory.domain.repository.EmployeeRepository
import com.company.directory.domain.repository.SyncStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlin.Result
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EmployeeRepositoryImpl @Inject constructor(
    private val employeeDao: EmployeeDao,
    private val employeeApi: EmployeeApi,
    private val mapper: EmployeeMapper
) : EmployeeRepository {

    private val _syncStatus = MutableStateFlow(SyncStatus.SYNCED)

    override fun getSyncStatus(): Flow<SyncStatus> = _syncStatus.asStateFlow()

    override fun getEmployees(): Flow<List<Employee>> {
        return employeeDao.getAllEmployees().map { entities ->
            entities.map(mapper::entityToDomain)
        }
    }

    override fun getEmployeeById(id: String): Flow<Employee?> {
        return employeeDao.getEmployeeById(id).map { entity ->
            entity?.let(mapper::entityToDomain)
        }
    }

    override fun searchEmployees(query: String): Flow<List<Employee>> {
        return employeeDao.searchEmployees(query).map { entities ->
            entities.map(mapper::entityToDomain)
        }
    }

    override fun getFavoriteEmployees(): Flow<List<Employee>> {
        return employeeDao.getFavoriteEmployees().map { entities ->
            entities.map(mapper::entityToDomain)
        }
    }

    override suspend fun toggleFavorite(id: String) {
        employeeDao.toggleFavorite(id)
    }

    override suspend fun syncEmployees(): Result<Unit> {
        _syncStatus.value = SyncStatus.SYNCING
        return try {
            val response = employeeApi.getEmployees()
            val favoriteIds = employeeDao.getFavoriteIds().toSet()

            val entities = response.employees.map { dto ->
                val entity = mapper.dtoToEntity(dto)
                if (dto.id in favoriteIds) entity.copy(isFavorite = true) else entity
            }

            employeeDao.upsertAll(entities)

            val remoteIds = response.employees.map { it.id }
            employeeDao.deleteMissing(remoteIds)

            _syncStatus.value = SyncStatus.SYNCED
            Result.success(Unit)
        } catch (e: Exception) {
            val hasData = employeeDao.count() > 0
            _syncStatus.value = if (hasData) SyncStatus.OFFLINE else SyncStatus.ERROR
            Result.failure(e)
        }
    }
}
