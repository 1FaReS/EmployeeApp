package com.company.directory.domain.usecase

import com.company.directory.domain.repository.EmployeeRepository
import javax.inject.Inject

class SyncEmployeesUseCase @Inject constructor(
    private val repository: EmployeeRepository
) {
    suspend operator fun invoke(): Result<Unit> = repository.syncEmployees()
}
