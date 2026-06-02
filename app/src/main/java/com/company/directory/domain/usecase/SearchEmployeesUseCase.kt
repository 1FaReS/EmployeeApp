package com.company.directory.domain.usecase

import com.company.directory.domain.model.Employee
import com.company.directory.domain.repository.EmployeeRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class SearchEmployeesUseCase @Inject constructor(
    private val repository: EmployeeRepository
) {
    operator fun invoke(query: String): Flow<List<Employee>> =
        repository.searchEmployees(query)
}
