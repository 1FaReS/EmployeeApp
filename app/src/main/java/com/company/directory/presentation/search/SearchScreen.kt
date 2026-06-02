package com.company.directory.presentation.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.PeopleOutline
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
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

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SearchScreen(
    onEmployeeClick: (String) -> Unit,
    viewModel: SearchViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val query by viewModel.query.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Search") },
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
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            SearchField(
                query = query,
                onQueryChange = viewModel::onQueryChanged,
                onClear = { viewModel.onQueryChanged("") },
                modifier = Modifier.padding(
                    start = DirectorySpacing.lg,
                    end = DirectorySpacing.lg,
                    bottom = DirectorySpacing.md
                )
            )

            when (val state = uiState) {
                is UiState.Loading -> {
                    SearchLoading()
                }
                is UiState.Error -> {
                    ErrorState(
                        message = state.message,
                        onRetry = { viewModel.onQueryChanged(query) },
                        modifier = Modifier.weight(1f),
                        title = "Search unavailable"
                    )
                }
                is UiState.Success -> {
                    when {
                        query.isBlank() -> {
                            SearchGuidance(
                                onSuggestionClick = viewModel::onQueryChanged,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        state.data.isEmpty() -> {
                            EmptyState(
                                title = "No matching employees",
                                subtitle = "Try a name, department, or job title.",
                                icon = Icons.Outlined.Search,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        else -> {
                            SearchResults(
                                query = query,
                                employees = state.data,
                                onEmployeeClick = onEmployeeClick,
                                onFavoriteClick = { id -> viewModel.toggleFavorite(id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier.fillMaxWidth(),
        singleLine = true,
        shape = MaterialTheme.shapes.medium,
        placeholder = { Text("Name, role, or department") },
        leadingIcon = {
            Icon(
                imageVector = Icons.Outlined.Search,
                contentDescription = null
            )
        },
        trailingIcon = {
            if (query.isNotBlank()) {
                IconButton(onClick = onClear) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Clear search"
                    )
                }
            }
        },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search)
    )
}

@Composable
private fun SearchResults(
    query: String,
    employees: List<Employee>,
    onEmployeeClick: (String) -> Unit,
    onFavoriteClick: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = DirectorySpacing.xl),
        verticalArrangement = Arrangement.spacedBy(DirectorySpacing.md)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = DirectorySpacing.lg, vertical = DirectorySpacing.xs),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${employees.size} result${if (employees.size == 1) "" else "s"}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.size(DirectorySpacing.sm))
                Text(
                    text = "for \"$query\"",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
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
private fun SearchLoading() {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = DirectorySpacing.lg,
            end = DirectorySpacing.lg,
            bottom = DirectorySpacing.xl
        ),
        verticalArrangement = Arrangement.spacedBy(DirectorySpacing.md)
    ) {
        items(5) {
            EmployeeListItemShimmer()
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SearchGuidance(
    onSuggestionClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = DirectorySpacing.xl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Outlined.PeopleOutline,
            contentDescription = null,
            modifier = Modifier.size(56.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.size(DirectorySpacing.lg))
        Text(
            text = "Find anyone in the saved directory",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.size(DirectorySpacing.sm))
        Text(
            text = "Search runs against local data, so cached profiles remain discoverable offline.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.size(DirectorySpacing.lg))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(DirectorySpacing.sm),
            verticalArrangement = Arrangement.spacedBy(DirectorySpacing.sm)
        ) {
            listOf("Engineering", "Product", "Design", "Engineer").forEach { suggestion ->
                AssistChip(
                    onClick = { onSuggestionClick(suggestion) },
                    label = { Text(suggestion) },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        labelColor = MaterialTheme.colorScheme.onSecondaryContainer
                    ),
                    border = null
                )
            }
        }
    }
}
