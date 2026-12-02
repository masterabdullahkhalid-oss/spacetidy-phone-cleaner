package com.kmtech.spacetidy.main.ui.dashboard

import android.text.format.Formatter
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.twotone.DataUsage
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kmtech.spacetidy.R
import com.kmtech.spacetidy.common.compose.preview.Preview2
import com.kmtech.spacetidy.common.compose.preview.PreviewWrapper
import com.kmtech.spacetidy.main.ui.dashboard.cards.common.DashboardCard

/** Current primary-storage figures for the dashboard overview header. */
data class StorageOverviewState(
    val usedBytes: Long,
    val totalBytes: Long,
) {
    val freeBytes: Long get() = (totalBytes - usedBytes).coerceAtLeast(0L)
    val usedFraction: Float
        get() = if (totalBytes > 0L) (usedBytes.toFloat() / totalBytes).coerceIn(0f, 1f) else 0f
}

/**
 * Top-of-dashboard storage overview: how much space is free, a used/total bar, and the used figure.
 * Turns the bar to the error colour when the volume is nearly full so "running low" is obvious.
 */
@Composable
internal fun StorageOverviewHeader(
    modifier: Modifier = Modifier,
    state: StorageOverviewState?,
    onClick: () -> Unit = {},
    primaryActionLabel: String? = null,
    primaryActionEnabled: Boolean = true,
    onPrimaryAction: () -> Unit = {},
) {
    if (state == null) return
    val context = LocalContext.current
    val nearlyFull = state.usedFraction >= 0.9f

    DashboardCard(modifier = modifier, onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.TwoTone.DataUsage,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.dashboard_storage_overview_title),
                style = MaterialTheme.typography.titleMedium,
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = Formatter.formatShortFileSize(context, state.freeBytes),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Medium,
                // Healthy free space reads in brand green; turns to the error colour when nearly full.
                color = if (nearlyFull) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = stringResource(
                    R.string.dashboard_storage_free_of_total_x,
                    Formatter.formatShortFileSize(context, state.totalBytes),
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        LinearProgressIndicator(
            progress = { state.usedFraction },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = if (nearlyFull) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            strokeCap = StrokeCap.Round,
            gapSize = 0.dp,
            drawStopIndicator = {},
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = stringResource(
                R.string.dashboard_storage_used_x,
                Formatter.formatShortFileSize(context, state.usedBytes),
            ),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        if (primaryActionLabel != null) {
            Spacer(modifier = Modifier.height(14.dp))
            Button(
                onClick = onPrimaryAction,
                enabled = primaryActionEnabled,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(text = primaryActionLabel)
            }
        }
    }
}

@Preview2
@Composable
private fun StorageOverviewHeaderPreview() {
    PreviewWrapper {
        StorageOverviewHeader(
            state = StorageOverviewState(
                usedBytes = 92L * 1024 * 1024 * 1024,
                totalBytes = 128L * 1024 * 1024 * 1024,
            ),
            primaryActionLabel = "Free up space",
        )
    }
}

@Preview2
@Composable
private fun StorageOverviewHeaderFullPreview() {
    PreviewWrapper {
        StorageOverviewHeader(
            state = StorageOverviewState(
                usedBytes = 121L * 1024 * 1024 * 1024,
                totalBytes = 128L * 1024 * 1024 * 1024,
            ),
        )
    }
}
