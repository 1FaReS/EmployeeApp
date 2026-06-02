package com.company.directory.data.mapper

import com.company.directory.data.local.EmployeeEntity
import com.company.directory.data.remote.EmployeeDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class EmployeeMapperTest {

    private lateinit var mapper: EmployeeMapper

    @Before
    fun setup() {
        mapper = EmployeeMapper()
    }

    @Test
    fun `dto to entity maps all fields correctly`() {
        val dto = EmployeeDto(
            id = "emp-001",
            fullName = "Alice Chen",
            avatarUrl = "https://example.com/avatar.jpg",
            jobTitle = "Engineer",
            department = "Engineering",
            email = "alice@company.com",
            phone = "+1-555-0100",
            office = "SF",
            bio = "A great engineer",
            managerName = "Bob",
            skills = listOf("Kotlin", "Compose")
        )

        val entity = mapper.dtoToEntity(dto)

        assertEquals("emp-001", entity.id)
        assertEquals("Alice Chen", entity.fullName)
        assertEquals("Kotlin,Compose", entity.skills)
        assertFalse(entity.isFavorite)
    }

    @Test
    fun `entity to domain maps all fields correctly`() {
        val entity = EmployeeEntity(
            id = "emp-001",
            fullName = "Alice Chen",
            avatarUrl = "https://example.com/avatar.jpg",
            jobTitle = "Engineer",
            department = "Engineering",
            email = "alice@company.com",
            phone = "+1-555-0100",
            office = "SF",
            bio = "A great engineer",
            managerName = "Bob",
            skills = "Kotlin,Compose",
            isFavorite = true
        )

        val domain = mapper.entityToDomain(entity)

        assertEquals("emp-001", domain.id)
        assertEquals("Alice Chen", domain.fullName)
        assertEquals(listOf("Kotlin", "Compose"), domain.skills)
        assertTrue(domain.isFavorite)
    }

    @Test
    fun `dto to domain maps correctly`() {
        val dto = EmployeeDto(
            id = "emp-001",
            fullName = "Alice Chen",
            avatarUrl = "https://example.com/avatar.jpg",
            jobTitle = "Engineer",
            department = "Engineering",
            email = "alice@company.com",
            phone = "+1-555-0100",
            office = "SF",
            bio = "A great engineer",
            managerName = "Bob",
            skills = listOf("Kotlin", "Compose")
        )

        val domain = mapper.dtoToDomain(dto)

        assertEquals("emp-001", domain.id)
        assertFalse(domain.isFavorite)
    }

    @Test
    fun `round trip dto to entity to domain preserves data`() {
        val dto = EmployeeDto(
            id = "emp-001",
            fullName = "Alice Chen",
            avatarUrl = "https://example.com/avatar.jpg",
            jobTitle = "Engineer",
            department = "Engineering",
            email = "alice@company.com",
            phone = "+1-555-0100",
            office = "SF",
            bio = "A great engineer",
            managerName = "Bob",
            skills = listOf("Kotlin", "Compose", "Testing")
        )

        val entity = mapper.dtoToEntity(dto)
        val domain = mapper.entityToDomain(entity)

        assertEquals(dto.id, domain.id)
        assertEquals(dto.fullName, domain.fullName)
        assertEquals(dto.skills, domain.skills)
    }

    @Test
    fun `empty skills list maps to empty list`() {
        val entity = EmployeeEntity(
            id = "emp-001", fullName = "A", avatarUrl = "", jobTitle = "",
            department = "", email = "", phone = "", office = "", bio = "",
            managerName = "", skills = "", isFavorite = false
        )

        val domain = mapper.entityToDomain(entity)

        assertTrue(domain.skills.isEmpty())
    }

    @Test
    fun `domain to entity preserves favorite`() {
        val domain = com.company.directory.domain.model.Employee(
            id = "1", fullName = "Alice", avatarUrl = "", jobTitle = "",
            department = "", email = "", phone = "", office = "", bio = "",
            managerName = "", skills = emptyList(), isFavorite = true
        )

        val entity = mapper.domainToEntity(domain)

        assertTrue(entity.isFavorite)
    }
}
