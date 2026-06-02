package com.company.directory.presentation.employeedetail

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Business
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.company.directory.domain.model.Employee
import com.company.directory.presentation.common.UiState
import com.company.directory.presentation.common.components.EmployeeAvatar
import com.company.directory.presentation.common.components.ErrorState
import com.company.directory.presentation.common.components.ShimmerEffect
import com.company.directory.presentation.common.components.ThemeModeSwitch
import com.company.directory.presentation.common.theme.DirectorySpacing
import com.company.directory.presentation.common.theme.FavoriteGold

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun EmployeeDetailScreen(
    onBack: () -> Unit,
    viewModel: EmployeeDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    val employee = (uiState as? UiState.Success)?.data
                    Text(
                        text = employee?.fullName ?: "Profile",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                actions = {
                    ThemeModeSwitch()
                    val state = uiState
                    if (state is UiState.Success) {
                        IconButton(onClick = { viewModel.toggleFavorite() }) {
                            Icon(
                                imageVector = if (state.data.isFavorite) Icons.Filled.Star
                                else Icons.Outlined.StarBorder,
                                contentDescription = if (state.data.isFavorite) {
                                    "Remove from favorites"
                                } else {
                                    "Add to favorites"
                                },
                                tint = if (state.data.isFavorite) FavoriteGold
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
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
                EmployeeDetailLoading(
                    modifier = Modifier.padding(padding)
                )
            }
            is UiState.Error -> {
                ErrorState(
                    message = state.message,
                    onRetry = { viewModel.loadEmployee() },
                    modifier = Modifier.padding(padding),
                    title = "Profile unavailable"
                )
            }
            is UiState.Success -> {
                val employee = state.data
                LazyColumn(
                    modifier = Modifier
                        .padding(padding)
                        .fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = DirectorySpacing.lg,
                        end = DirectorySpacing.lg,
                        top = DirectorySpacing.md,
                        bottom = DirectorySpacing.xxl
                    ),
                    verticalArrangement = Arrangement.spacedBy(DirectorySpacing.lg)
                ) {
                    item {
                        ProfileHero(employee = employee)
                    }
                    item {
                        ProfileSection(title = "Contact") {
                            ContactRow(
                                icon = Icons.Outlined.Email,
                                label = "Email",
                                value = employee.email,
                                onClick = {
                                    context.startActivity(
                                        Intent(Intent.ACTION_SENDTO).apply {
                                            data = Uri.parse("mailto:${employee.email}")
                                        }
                                    )
                                }
                            )
                            ContactRow(
                                icon = Icons.Outlined.Phone,
                                label = "Phone",
                                value = employee.phone,
                                onClick = {
                                    context.startActivity(
                                        Intent(Intent.ACTION_DIAL).apply {
                                            data = Uri.parse("tel:${employee.phone}")
                                        }
                                    )
                                }
                            )
                            ContactRow(
                                icon = Icons.Outlined.Place,
                                label = "Office",
                                value = employee.office,
                                onClick = {
                                    val uri = Uri.parse("geo:0,0?q=${employee.office}")
                                    context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                                }
                            )
                        }
                    }
                    item {
                        ProfileSection(title = "About") {
                            Text(
                                text = employee.bio,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    if (employee.managerName.isNotBlank()) {
                        item {
                            ProfileSection(title = "Reporting") {
                                DetailRow(
                                    icon = Icons.Outlined.Groups,
                                    label = "Manager",
                                    value = employee.managerName
                                )
                            }
                        }
                    }
                    item {
                        ProfileSection(title = "Skills") {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(DirectorySpacing.sm),
                                verticalArrangement = Arrangement.spacedBy(DirectorySpacing.sm)
                            ) {
                                employee.skills.forEach { skill ->
                                    AssistChip(
                                        onClick = { },
                                        label = { Text(skill) },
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
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProfileHero(employee: Employee) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.58f)
    ) {
        Column(
            modifier = Modifier.padding(DirectorySpacing.xl),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            EmployeeAvatar(
                fullName = employee.fullName,
                avatarUrl = employee.avatarUrl,
                size = 104.dp,
                modifier = Modifier.clip(CircleShape)
            )
            Spacer(modifier = Modifier.size(DirectorySpacing.lg))
            Text(
                text = employee.fullName,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Text(
                text = employee.jobTitle,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.82f)
            )
            Spacer(modifier = Modifier.size(DirectorySpacing.md))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(DirectorySpacing.sm),
                verticalArrangement = Arrangement.spacedBy(DirectorySpacing.sm)
            ) {
                HeroPill(icon = Icons.Outlined.Business, text = employee.department)
                HeroPill(icon = Icons.Outlined.Place, text = employee.office)
            }
        }
    }
}

@Composable
private fun HeroPill(
    icon: ImageVector,
    text: String
) {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.74f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = DirectorySpacing.md, vertical = DirectorySpacing.sm),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(DirectorySpacing.xs))
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun ProfileSection(
    title: String,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(DirectorySpacing.lg)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.size(DirectorySpacing.md))
            content()
        }
    }
}

@Composable
private fun ContactRow(
    icon: ImageVector,
    label: String,
    value: String,
    onClick: () -> Unit
) {
    DetailRow(
        icon = icon,
        label = label,
        value = value,
        modifier = Modifier.clickable(onClick = onClick)
    )
}

@Composable
private fun DetailRow(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = DirectorySpacing.sm),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = MaterialTheme.shapes.small,
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.56f)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier
                    .padding(DirectorySpacing.sm)
                    .size(20.dp),
                tint = MaterialTheme.colorScheme.primary
            )
        }
        Spacer(modifier = Modifier.width(DirectorySpacing.md))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun EmployeeDetailLoading(modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(DirectorySpacing.lg),
        verticalArrangement = Arrangement.spacedBy(DirectorySpacing.lg)
    ) {
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp
            ) {
                Column(
                    modifier = Modifier.padding(DirectorySpacing.xl),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    ShimmerEffect(width = 104.dp, height = 104.dp, modifier = Modifier.clip(CircleShape))
                    Spacer(modifier = Modifier.size(DirectorySpacing.lg))
                    ShimmerEffect(width = 180.dp, height = 24.dp)
                    Spacer(modifier = Modifier.size(DirectorySpacing.sm))
                    ShimmerEffect(width = 132.dp, height = 16.dp)
                }
            }
        }
        items(3) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp
            ) {
                Column(modifier = Modifier.padding(DirectorySpacing.lg)) {
                    ShimmerEffect(width = 92.dp, height = 18.dp)
                    Spacer(modifier = Modifier.size(DirectorySpacing.md))
                    ShimmerEffect(width = 240.dp, height = 14.dp)
                    Spacer(modifier = Modifier.size(DirectorySpacing.sm))
                    ShimmerEffect(width = 196.dp, height = 14.dp)
                }
            }
        }
    }
}
