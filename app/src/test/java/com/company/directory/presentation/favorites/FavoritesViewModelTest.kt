package com.company.directory.presentation.favorites

import app.cash.turbine.test
import com.company.directory.domain.model.Employee
import com.company.directory.domain.repository.EmployeeRepository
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
class FavoritesViewModelTest {

    private val repository: EmployeeRepository = mockk()
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase = mockk()
    private lateinit var viewModel: FavoritesViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @After
    fun cleanup() {
        Dispatchers.resetMain()
    }

    @Test
    fun `loadFavorites emits favorites from repository`() = runTest {
        val favorites = listOf(
            Employee("1", "Alice", "url", "Engineer", "Engineering",
                "a@b.com", "555", "SF", "Bio", "Bob", listOf("Kotlin"), true)
        )
        every { repository.getFavoriteEmployees() } returns flowOf(favorites)

        viewModel = FavoritesViewModel(repository, toggleFavoriteUseCase)
        advanceUntilIdle()

        viewModel.uiState.test {
            val state = awaitItem()
            assertTrue(state is UiState.Success)
            assertEquals(1, (state as UiState.Success).data.size)
            cancelAndConsumeRemainingEvents()
        }
    }

    @Test
    fun `empty favorites shows success with empty list`() = runTest {
        every { repository.getFavoriteEmployees() } returns flowOf(emptyList())

        viewModel = FavoritesViewModel(repository, toggleFavoriteUseCase)
        advanceUntilIdle()

        viewModel.uiState.test {
            val state = awaitItem()
            assertTrue(state is UiState.Success)
            assertTrue((state as UiState.Success).data.isEmpty())
            cancelAndConsumeRemainingEvents()
        }
    }

    @Test
    fun `toggleFavorite delegates to use case`() = runTest {
        every { repository.getFavoriteEmployees() } returns flowOf(emptyList())
        coEvery { toggleFavoriteUseCase("1") } returns Unit

        viewModel = FavoritesViewModel(repository, toggleFavoriteUseCase)

        viewModel.toggleFavorite("1")
        advanceUntilIdle()

        coVerify { toggleFavoriteUseCase("1") }
    }
}
