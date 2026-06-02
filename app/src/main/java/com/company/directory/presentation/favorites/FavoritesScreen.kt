package com.company.directory.presentation.favorites

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.company.directory.domain.model.Employee
import com.company.directory.presentation.common.UiState
import com.company.directory.presentation.common.components.EmployeeListItemShimmer
import com.company.directory.presentation.common.components.EmptyState
import com.company.directory.presentation.common.components.ErrorState
import com.company.directory.presentation.common.components.ThemeModeSwitch
import com.company.directory.presentation.common.theme.DirectorySpacing
import com.company.directory.presentation.employeelist.EmployeeListItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesScreen(
    onEmployeeClick: (String) -> Unit,
    viewModel: FavoritesViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Favorites") },
                actions = {
                    ThemeModeSwitch()
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    scrolledContainerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { padding ->
        when (val state = uiState) {
            is UiState.Loading -> {
                FavoritesLoading(
                    modifier = Modifier.padding(padding)
                )
            }
            is UiState.Error -> {
                ErrorState(
                    message = state.message,
                    onRetry = { viewModel.loadFavorites() },
                    modifier = Modifier.padding(padding),
                    title = "Favorites unavailable"
                )
            }
            is UiState.Success -> {
                if (state.data.isEmpty()) {
                    EmptyState(
                        title = "No favorites yet",
                        subtitle = "Star teammates from Directory or Search. Favorites are saved locally and survive syncs.",
                        icon = Icons.Outlined.StarBorder,
                        modifier = Modifier.padding(padding)
                    )
                } else {
                    FavoriteList(
                        employees = state.data,
                        onEmployeeClick = onEmployeeClick,
                        onFavoriteClick = { id -> viewModel.toggleFavorite(id) },
                        modifier = Modifier.padding(padding)
                    )
                }
            }
        }
    }
}

@Composable
private fun FavoriteList(
    employees: List<Employee>,
    onEmployeeClick: (String) -> Unit,
    onFavoriteClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = DirectorySpacing.xl),
        verticalArrangement = Arrangement.spacedBy(DirectorySpacing.md)
    ) {
        item {
            FavoritesOverview(
                count = employees.size,
                modifier = Modifier.padding(horizontal = DirectorySpacing.lg, vertical = DirectorySpacing.sm)
            )
        }
        items(items = employees, key = { it.id }) { employee ->
            EmployeeListItem(
                employee = employee,
                onItemClick = { onEmployeeClick(employee.id) },
                onFavoriteClick = { onFavoriteClick(employee.id) },
                modifier = Modifier.padding(horizontal = DirectorySpacing.lg)
            )
        }
    }
}

@Composable
private fun FavoritesOverview(
    count: Int,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp
    ) {
        Column(modifier = Modifier.padding(DirectorySpacing.lg)) {
            Text(
                text = "$count saved ${if (count == 1) "profile" else "profiles"}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.size(DirectorySpacing.xs))
            Text(
                text = "Quick access to the people you work with most, even when offline.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun FavoritesLoading(modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(DirectorySpacing.lg),
        verticalArrangement = Arrangement.spacedBy(DirectorySpacing.md)
    ) {
        items(6) {
            EmployeeListItemShimmer()
        }
    }
}
