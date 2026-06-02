package com.company.directory.domain.usecase

import com.company.directory.domain.model.Employee
import com.company.directory.domain.repository.EmployeeRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetEmployeesUseCase @Inject constructor(
    private val repository: EmployeeRepository
) {
    operator fun invoke(): Flow<List<Employee>> = repository.getEmployees()
}
