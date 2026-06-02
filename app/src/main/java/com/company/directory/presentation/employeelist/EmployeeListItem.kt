package com.company.directory.presentation.employeelist

import android.content.res.Configuration
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Business
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.company.directory.domain.model.Employee
import com.company.directory.presentation.common.components.EmployeeAvatar
import com.company.directory.presentation.common.theme.DirectorySpacing
import com.company.directory.presentation.common.theme.EmployeeDirectoryTheme
import com.company.directory.presentation.common.theme.FavoriteGold

@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
fun EmployeeListItem(
    employee: Employee,
    onItemClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    modifier: Modifier = Modifier,
    showOffice: Boolean = true
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .combinedClickable(onClick = onItemClick),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.52f),
                    shape = MaterialTheme.shapes.medium
                )
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            EmployeeAvatar(
                fullName = employee.fullName,
                avatarUrl = employee.avatarUrl,
                size = 56.dp
            )

            Spacer(modifier = Modifier.width(DirectorySpacing.lg))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = employee.fullName,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = employee.jobTitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.size(DirectorySpacing.sm))
                FlowRow(
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(DirectorySpacing.sm),
                    verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(DirectorySpacing.xs)
                ) {
                    MetadataPill(
                        icon = Icons.Outlined.Business,
                        text = employee.department
                    )
                    if (showOffice) {
                        MetadataPill(
                            icon = Icons.Outlined.Place,
                            text = employee.office
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(DirectorySpacing.sm))
            FavoriteButton(
                isFavorite = employee.isFavorite,
                onClick = onFavoriteClick
            )
        }
    }
}

@Composable
private fun FavoriteButton(
    isFavorite: Boolean,
    onClick: () -> Unit
) {
    val tint by animateColorAsState(
        targetValue = if (isFavorite) FavoriteGold else MaterialTheme.colorScheme.onSurfaceVariant,
        label = "favorite_color"
    )
    val scale by animateFloatAsState(
        targetValue = if (isFavorite) 1.12f else 1f,
        label = "favorite_scale"
    )

    IconButton(onClick = onClick) {
        Icon(
            imageVector = if (isFavorite) Icons.Filled.Star else Icons.Outlined.StarBorder,
            contentDescription = if (isFavorite) "Remove from favorites" else "Add to favorites",
            modifier = Modifier.graphicsLayer(
                scaleX = scale,
                scaleY = scale
            ),
            tint = tint
        )
    }
}

@Composable
private fun MetadataPill(
    icon: ImageVector,
    text: String
) {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.56f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = DirectorySpacing.sm, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(14.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.width(DirectorySpacing.xs))
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun EmployeeListItemPreview() {
    EmployeeDirectoryTheme(dynamicColor = false) {
        EmployeeListItem(
            employee = Employee(
                id = "emp-001",
                fullName = "Alice Chen",
                avatarUrl = "",
                jobTitle = "Senior Software Engineer",
                department = "Engineering",
                email = "alice.chen@company.com",
                phone = "+1 (555) 001-0001",
                office = "San Francisco",
                bio = "Builds scalable platform systems.",
                managerName = "Bob Smith",
                skills = listOf("Kotlin", "Compose"),
                isFavorite = true
            ),
            onItemClick = {},
            onFavoriteClick = {}
        )
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun EmployeeListItemDarkPreview() {
    EmployeeDirectoryTheme(dynamicColor = false) {
        EmployeeListItem(
            employee = Employee(
                id = "emp-017",
                fullName = "Maya Johnson",
                avatarUrl = "",
                jobTitle = "Product Design Lead",
                department = "Design",
                email = "maya.johnson@company.com",
                phone = "+1 (555) 001-0002",
                office = "New York",
                bio = "Leads product design systems.",
                managerName = "Alice Chen",
                skills = listOf("Research", "Design Systems"),
                isFavorite = false
            ),
            onItemClick = {},
            onFavoriteClick = {}
        )
    }
}
