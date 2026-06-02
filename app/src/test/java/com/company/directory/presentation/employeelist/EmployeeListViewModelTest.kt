package com.company.directory.presentation.employeelist

import app.cash.turbine.test
import com.company.directory.domain.model.Employee
import com.company.directory.domain.repository.EmployeeRepository
import com.company.directory.domain.repository.SyncStatus
import com.company.directory.domain.usecase.GetEmployeesUseCase
import com.company.directory.domain.usecase.SyncEmployeesUseCase
import com.company.directory.domain.usecase.ToggleFavoriteUseCase
import com.company.directory.presentation.common.UiState
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class EmployeeListViewModelTest {

    private val getEmployeesUseCase: GetEmployeesUseCase = mockk()
    private val syncEmployeesUseCase: SyncEmployeesUseCase = mockk()
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase = mockk()
    private val repository: EmployeeRepository = mockk()

    private lateinit var viewModel: EmployeeListViewModel

    private val testEmployees = listOf(
        Employee("1", "Alice", "url", "Engineer", "Engineering",
            "a@b.com", "555", "SF", "Bio", "Bob", listOf("Kotlin")),
        Employee("2", "Bob", "url", "Designer", "Design",
            "b@b.com", "555", "SF", "Bio", "Carol", listOf("Figma"))
    )

    @Before
    fun setup() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @After
    fun cleanup() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state loads employees and triggers sync`() = runTest {
        every { getEmployeesUseCase() } returns flowOf(testEmployees)
        coEvery { syncEmployeesUseCase() } returns Result.success(Unit)
        every { repository.getSyncStatus() } returns flowOf(SyncStatus.SYNCED)

        viewModel = EmployeeListViewModel(
            getEmployeesUseCase, syncEmployeesUseCase, toggleFavoriteUseCase, repository
        )
        advanceUntilIdle()

        viewModel.uiState.test {
            val state = awaitItem()
            assertTrue(state is UiState.Success)
            assertEquals(2, (state as UiState.Success).data.size)
            cancelAndConsumeRemainingEvents()
        }
    }

    @Test
    fun `sync delegates to sync use case`() = runTest {
        every { getEmployeesUseCase() } returns flowOf(testEmployees)
        coEvery { syncEmployeesUseCase() } returns Result.success(Unit)
        every { repository.getSyncStatus() } returns flowOf(SyncStatus.SYNCED)

        viewModel = EmployeeListViewModel(
            getEmployeesUseCase, syncEmployeesUseCase, toggleFavoriteUseCase, repository
        )

        viewModel.sync()
        advanceUntilIdle()

        coVerify { syncEmployeesUseCase() }
    }

    @Test
    fun `toggleFavorite delegates to use case`() = runTest {
        every { getEmployeesUseCase() } returns flowOf(testEmployees)
        coEvery { syncEmployeesUseCase() } returns Result.success(Unit)
        every { repository.getSyncStatus() } returns flowOf(SyncStatus.SYNCED)
        coEvery { toggleFavoriteUseCase("1") } returns Unit

        viewModel = EmployeeListViewModel(
            getEmployeesUseCase, syncEmployeesUseCase, toggleFavoriteUseCase, repository
        )

        viewModel.toggleFavorite("1")
        advanceUntilIdle()

        coVerify { toggleFavoriteUseCase("1") }
    }
}
