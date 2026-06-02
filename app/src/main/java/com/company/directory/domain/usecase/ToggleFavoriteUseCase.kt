package com.company.directory.domain.usecase

import com.company.directory.domain.repository.EmployeeRepository
import javax.inject.Inject

class ToggleFavoriteUseCase @Inject constructor(
    private val repository: EmployeeRepository
) {
    suspend operator fun invoke(id: String) = repository.toggleFavorite(id)
}
