package com.company.directory.presentation.common.components

import android.content.res.Configuration
import android.text.format.DateUtils
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.company.directory.domain.repository.SyncStatus
import com.company.directory.presentation.common.theme.DirectorySpacing
import com.company.directory.presentation.common.theme.EmployeeDirectoryTheme

@Composable
fun SyncStatusBar(
    status: SyncStatus,
    modifier: Modifier = Modifier,
    lastSyncedAtMillis: Long? = null,
    showWhenSynced: Boolean = false
) {
    val statusUi = when (status) {
        SyncStatus.SYNCED -> SyncStatusUi(
            title = "Directory synced",
            message = lastSyncedAtMillis?.let { "Updated ${relativeTime(it)}" }
                ?: "Saved employees are available offline.",
            icon = Icons.Outlined.CloudDone,
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.56f),
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
        SyncStatus.SYNCING -> SyncStatusUi(
            title = "Syncing directory",
            message = "Refreshing saved employee data.",
            icon = Icons.Outlined.Sync,
            containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.72f),
            contentColor = MaterialTheme.colorScheme.onTertiaryContainer
        )
        SyncStatus.OFFLINE -> SyncStatusUi(
            title = "Offline mode",
            message = lastSyncedAtMillis?.let { "Showing cached data from ${relativeTime(it)}." }
                ?: "Showing cached employee data.",
            icon = Icons.Outlined.CloudOff,
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
        )
        SyncStatus.ERROR -> SyncStatusUi(
            title = "Sync unavailable",
            message = "Retry when a connection is available.",
            icon = Icons.Outlined.ErrorOutline,
            containerColor = MaterialTheme.colorScheme.errorContainer,
            contentColor = MaterialTheme.colorScheme.onErrorContainer
        )
    }

    AnimatedVisibility(
        visible = showWhenSynced || status != SyncStatus.SYNCED,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        Surface(
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = DirectorySpacing.lg, vertical = DirectorySpacing.sm),
            shape = MaterialTheme.shapes.medium,
            color = statusUi.containerColor
        ) {
            Row(
                modifier = Modifier.padding(horizontal = DirectorySpacing.md, vertical = DirectorySpacing.sm)
            ) {
                if (status == SyncStatus.SYNCING) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = statusUi.contentColor
                    )
                } else {
                    Icon(
                        imageVector = statusUi.icon,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                        tint = statusUi.contentColor
                    )
                }
                Spacer(modifier = Modifier.width(DirectorySpacing.md))
                Column {
                    Text(
                        text = statusUi.title,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = statusUi.contentColor
                    )
                    Text(
                        text = statusUi.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = statusUi.contentColor.copy(alpha = 0.82f)
                    )
                }
            }
        }
    }
}

private data class SyncStatusUi(
    val title: String,
    val message: String,
    val icon: ImageVector,
    val containerColor: Color,
    val contentColor: Color
)

private fun relativeTime(timeMillis: Long): String {
    return DateUtils.getRelativeTimeSpanString(
        timeMillis,
        System.currentTimeMillis(),
        DateUtils.MINUTE_IN_MILLIS
    ).toString()
}

@Preview(showBackground = true)
@Composable
private fun SyncStatusBarPreview() {
    EmployeeDirectoryTheme(dynamicColor = false) {
        Column {
            SyncStatusBar(
                status = SyncStatus.SYNCING,
                showWhenSynced = true
            )
            SyncStatusBar(
                status = SyncStatus.OFFLINE,
                lastSyncedAtMillis = System.currentTimeMillis() - 20 * DateUtils.MINUTE_IN_MILLIS,
                showWhenSynced = true
            )
        }
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SyncStatusBarDarkPreview() {
    EmployeeDirectoryTheme(dynamicColor = false) {
        Column {
            SyncStatusBar(
                status = SyncStatus.SYNCED,
                lastSyncedAtMillis = System.currentTimeMillis() - 8 * DateUtils.MINUTE_IN_MILLIS,
                showWhenSynced = true
            )
            SyncStatusBar(
                status = SyncStatus.ERROR,
                showWhenSynced = true
            )
        }
    }
}
