package com.company.directory.data.repository

import com.company.directory.data.local.EmployeeEntity
import com.company.directory.data.local.dao.EmployeeDao
import com.company.directory.data.mapper.EmployeeMapper
import com.company.directory.data.remote.EmployeeApi
import com.company.directory.data.remote.EmployeeDto
import com.company.directory.data.remote.EmployeeResponse
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class EmployeeRepositoryImplTest {

    private val employeeDao: EmployeeDao = mockk()
    private val employeeApi: EmployeeApi = mockk()
    private val mapper = EmployeeMapper()
    private lateinit var repository: EmployeeRepositoryImpl

    @Before
    fun setup() {
        repository = EmployeeRepositoryImpl(employeeDao, employeeApi, mapper)
    }

    @Test
    fun `getEmployees maps entities to domain models`() = runTest {
        val entities = listOf(
            EmployeeEntity("1", "Alice", "url", "Engineer", "Engineering",
                "a@b.com", "555", "SF", "Bio", "Bob", "Kotlin", true)
        )
        every { employeeDao.getAllEmployees() } returns flowOf(entities)

        val result = repository.getEmployees().first()

        assertEquals(1, result.size)
        assertEquals("Alice", result[0].fullName)
        assertTrue(result[0].isFavorite)
    }

    @Test
    fun `searchEmployees delegates to DAO with query`() {
        every { employeeDao.searchEmployees("Alice") } returns flowOf(emptyList())

        repository.searchEmployees("Alice")

        verify { employeeDao.searchEmployees("Alice") }
    }

    @Test
    fun `toggleFavorite delegates to DAO`() = runTest {
        coEvery { employeeDao.toggleFavorite("1") } returns Unit

        repository.toggleFavorite("1")

        coVerify { employeeDao.toggleFavorite("1") }
    }

    @Test
    fun `syncEmployees on success upserts data and deletes missing`() = runTest {
        val dtos = listOf(
            EmployeeDto("1", "Alice", "url", "Engineer", "Engineering",
                "a@b.com", "555", "SF", "Bio", "Bob", listOf("Kotlin"))
        )
        coEvery { employeeApi.getEmployees() } returns EmployeeResponse(dtos)
        coEvery { employeeDao.getFavoriteIds() } returns emptyList()
        coEvery { employeeDao.upsertAll(any()) } returns Unit
        coEvery { employeeDao.deleteMissing(any()) } returns Unit

        val result = repository.syncEmployees()

        assertTrue(result.isSuccess)
        coVerify { employeeDao.upsertAll(any()) }
        coVerify { employeeDao.deleteMissing(listOf("1")) }
    }

    @Test
    fun `syncEmployees on failure with cached data sets offline`() = runTest {
        coEvery { employeeApi.getEmployees() } throws RuntimeException("Network error")
        coEvery { employeeDao.count() } returns 5

        val result = repository.syncEmployees()

        assertTrue(result.isFailure)
    }

    @Test
    fun `syncEmployees on failure without cached data sets error`() = runTest {
        coEvery { employeeApi.getEmployees() } throws RuntimeException("Network error")
        coEvery { employeeDao.count() } returns 0

        val result = repository.syncEmployees()

        assertTrue(result.isFailure)
    }

    @Test
    fun `syncEmployees preserves favorite status`() = runTest {
        val dtos = listOf(
            EmployeeDto("1", "Alice", "url", "Engineer", "Engineering",
                "a@b.com", "555", "SF", "Bio", "Bob", listOf("Kotlin")),
            EmployeeDto("2", "Bob", "url", "Designer", "Design",
                "b@b.com", "555", "SF", "Bio", "Carol", listOf("Figma"))
        )
        coEvery { employeeApi.getEmployees() } returns EmployeeResponse(dtos)
        coEvery { employeeDao.getFavoriteIds() } returns listOf("1")
        coEvery { employeeDao.upsertAll(any()) } returns Unit
        coEvery { employeeDao.deleteMissing(any()) } returns Unit

        repository.syncEmployees()

        coVerify {
            employeeDao.upsertAll(match { entities ->
                entities.find { it.id == "1" }?.isFavorite == true &&
                entities.find { it.id == "2" }?.isFavorite == false
            })
        }
    }

    @Test
    fun `getFavoriteEmployees returns only favorites`() = runTest {
        val favorites = listOf(
            EmployeeEntity("1", "Alice", "url", "Engineer", "Engineering",
                "a@b.com", "555", "SF", "Bio", "Bob", "Kotlin", true)
        )
        every { employeeDao.getFavoriteEmployees() } returns flowOf(favorites)

        val result = repository.getFavoriteEmployees().first()

        assertEquals(1, result.size)
        assertTrue(result.all { it.isFavorite })
    }

    @Test
    fun `getEmployeeById returns mapped employee`() = runTest {
        val entity = EmployeeEntity("1", "Alice", "url", "Engineer", "Engineering",
            "a@b.com", "555", "SF", "Bio", "Bob", "Kotlin", false)
        every { employeeDao.getEmployeeById("1") } returns flowOf(entity)

        val result = repository.getEmployeeById("1").first()

        assertEquals("Alice", result?.fullName)
    }

    @Test
    fun `getEmployeeById returns null when not found`() = runTest {
        every { employeeDao.getEmployeeById("999") } returns flowOf(null)

        val result = repository.getEmployeeById("999").first()

        assertEquals(null, result)
    }
}
