package com.company.directory.presentation.search

import app.cash.turbine.test
import com.company.directory.domain.model.Employee
import com.company.directory.domain.usecase.SearchEmployeesUseCase
import com.company.directory.domain.usecase.ToggleFavoriteUseCase
import com.company.directory.presentation.common.UiState
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {

    private val searchEmployeesUseCase: SearchEmployeesUseCase = mockk()
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase = mockk()
    private lateinit var viewModel: SearchViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @After
    fun cleanup() {
        Dispatchers.resetMain()
    }

    @Test
    fun `empty query shows empty results`() = runTest {
        viewModel = SearchViewModel(searchEmployeesUseCase, toggleFavoriteUseCase)

        assertEquals("", viewModel.query.value)
        viewModel.uiState.test {
            val state = awaitItem()
            assertTrue(state is UiState.Success)
            assertTrue((state as UiState.Success).data.isEmpty())
            cancelAndConsumeRemainingEvents()
        }
    }

    @Test
    fun `query delegates to search use case after debounce`() = runTest {
        val results = listOf(
            Employee("1", "Alice", "url", "Engineer", "Engineering",
                "a@b.com", "555", "SF", "Bio", "Bob", listOf("Kotlin"))
        )
        every { searchEmployeesUseCase("Ali") } returns flowOf(results)

        viewModel = SearchViewModel(searchEmployeesUseCase, toggleFavoriteUseCase)

        viewModel.onQueryChanged("Ali")
        advanceTimeBy(400)

        viewModel.uiState.test {
            val state = awaitItem()
            assertTrue(state is UiState.Success)
            assertEquals(1, (state as UiState.Success).data.size)
            cancelAndConsumeRemainingEvents()
        }
    }
}
