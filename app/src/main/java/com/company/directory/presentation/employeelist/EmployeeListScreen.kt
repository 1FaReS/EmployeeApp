package com.company.directory.presentation.employeelist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.company.directory.domain.model.Employee
import com.company.directory.domain.repository.SyncStatus
import com.company.directory.presentation.common.UiState
import com.company.directory.presentation.common.components.EmployeeListItemShimmer
import com.company.directory.presentation.common.components.EmptyState
import com.company.directory.presentation.common.components.ErrorState
import com.company.directory.presentation.common.components.SyncStatusBar
import com.company.directory.presentation.common.components.ThemeModeSwitch
import com.company.directory.presentation.common.theme.DirectorySpacing

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmployeeListScreen(
    onEmployeeClick: (String) -> Unit,
    viewModel: EmployeeListViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()
    val syncStatus by viewModel.syncStatus.collectAsStateWithLifecycle()
    val lastSyncedAtMillis by viewModel.lastSyncedAtMillis.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Directory",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = "Browse cached employee profiles",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    ThemeModeSwitch()
                    IconButton(onClick = { viewModel.sync() }) {
                        Icon(
                            imageVector = Icons.Outlined.Refresh,
                            contentDescription = "Refresh directory"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    scrolledContainerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { padding ->
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = { viewModel.sync() },
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            when (val state = uiState) {
                is UiState.Loading -> {
                    LoadingDirectory(status = syncStatus)
                }
                is UiState.Success -> {
                    when {
                        state.data.isEmpty() && syncStatus == SyncStatus.ERROR -> {
                            ErrorState(
                                message = "No cached employees are available yet. Connect to the internet and try again.",
                                onRetry = { viewModel.sync() }
                            )
                        }
                        state.data.isEmpty() -> {
                            EmptyState(
                                title = "No employees yet",
                                subtitle = "Sync the directory to save employee profiles for offline access.",
                                icon = Icons.Outlined.Groups,
                                actionLabel = "Sync now",
                                onAction = { viewModel.sync() }
                            )
                        }
                        else -> {
                            EmployeeList(
                                employees = state.data,
                                syncStatus = syncStatus,
                                lastSyncedAtMillis = lastSyncedAtMillis,
                                onEmployeeClick = onEmployeeClick,
                                onFavoriteClick = { id -> viewModel.toggleFavorite(id) }
                            )
                        }
                    }
                }
                is UiState.Error -> {
                    ErrorState(
                        message = state.message,
                        onRetry = { viewModel.sync() }
                    )
                }
            }
        }
    }
}

@Composable
private fun LoadingDirectory(status: SyncStatus) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = DirectorySpacing.xl),
        verticalArrangement = Arrangement.spacedBy(DirectorySpacing.md)
    ) {
        item {
            SyncStatusBar(
                status = status,
                showWhenSynced = false
            )
        }
        items(8) {
            EmployeeListItemShimmer(
                modifier = Modifier.padding(horizontal = DirectorySpacing.lg)
            )
        }
    }
}

@Composable
private fun EmployeeList(
    employees: List<Employee>,
    syncStatus: SyncStatus,
    lastSyncedAtMillis: Long?,
    onEmployeeClick: (String) -> Unit,
    onFavoriteClick: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = DirectorySpacing.xl),
        verticalArrangement = Arrangement.spacedBy(DirectorySpacing.md)
    ) {
        item {
            SyncStatusBar(
                status = syncStatus,
                lastSyncedAtMillis = lastSyncedAtMillis,
                showWhenSynced = true
            )
        }
        item {
            DirectoryOverview(
                employeeCount = employees.size,
                favoriteCount = employees.count { it.isFavorite },
                modifier = Modifier.padding(horizontal = DirectorySpacing.lg)
            )
        }
        items(
            items = employees,
            key = { it.id }
        ) { employee ->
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
private fun DirectoryOverview(
    employeeCount: Int,
    favoriteCount: Int,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(DirectorySpacing.lg)
        ) {
            Text(
                text = "Company directory",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Profiles, favorites, and search stay usable from the local cache.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.size(DirectorySpacing.lg))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(DirectorySpacing.sm)
            ) {
                MetricItem(
                    value = employeeCount.toString(),
                    label = "Employees",
                    modifier = Modifier.weight(1f)
                )
                MetricItem(
                    value = favoriteCount.toString(),
                    label = "Favorites",
                    modifier = Modifier.weight(1f)
                )
                MetricItem(
                    value = "Offline",
                    label = "Ready",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun MetricItem(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
