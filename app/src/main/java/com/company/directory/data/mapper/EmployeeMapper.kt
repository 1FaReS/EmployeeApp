package com.company.directory.data.mapper

import com.company.directory.data.local.EmployeeEntity
import com.company.directory.data.remote.EmployeeDto
import com.company.directory.domain.model.Employee
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EmployeeMapper @Inject constructor() {

    fun dtoToEntity(dto: EmployeeDto): EmployeeEntity {
        return EmployeeEntity(
            id = dto.id,
            fullName = dto.fullName,
            avatarUrl = dto.avatarUrl,
            jobTitle = dto.jobTitle,
            department = dto.department,
            email = dto.email,
            phone = dto.phone,
            office = dto.office,
            bio = dto.bio,
            managerName = dto.managerName,
            skills = dto.skills.joinToString(",")
        )
    }

    fun entityToDomain(entity: EmployeeEntity): Employee {
        return Employee(
            id = entity.id,
            fullName = entity.fullName,
            avatarUrl = entity.avatarUrl,
            jobTitle = entity.jobTitle,
            department = entity.department,
            email = entity.email,
            phone = entity.phone,
            office = entity.office,
            bio = entity.bio,
            managerName = entity.managerName,
            skills = entity.skills.split(",").filter { it.isNotBlank() },
            isFavorite = entity.isFavorite
        )
    }

    fun dtoToDomain(dto: EmployeeDto): Employee {
        return Employee(
            id = dto.id,
            fullName = dto.fullName,
            avatarUrl = dto.avatarUrl,
            jobTitle = dto.jobTitle,
            department = dto.department,
            email = dto.email,
            phone = dto.phone,
            office = dto.office,
            bio = dto.bio,
            managerName = dto.managerName,
            skills = dto.skills
        )
    }

    fun domainToEntity(domain: Employee): EmployeeEntity {
        return EmployeeEntity(
            id = domain.id,
            fullName = domain.fullName,
            avatarUrl = domain.avatarUrl,
            jobTitle = domain.jobTitle,
            department = domain.department,
            email = domain.email,
            phone = domain.phone,
            office = domain.office,
            bio = domain.bio,
            managerName = domain.managerName,
            skills = domain.skills.joinToString(","),
            isFavorite = domain.isFavorite
        )
    }
}
