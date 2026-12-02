package com.kmtech.spacetidy.main.ui.dashboard.cards

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.kmtech.spacetidy.common.compose.preview.Preview2
import com.kmtech.spacetidy.common.compose.preview.PreviewWrapper

/** Lightweight section label that groups the tool cards (Clean / Manage / Analyze). */
data class SectionHeaderDashboardCardItem(
    @StringRes val titleRes: Int,
) : DashboardItem {
    override val stableId: Long = SECTION_STABLE_ID_BASE - titleRes

    private companion object {
        const val SECTION_STABLE_ID_BASE = -100_000L
    }
}

@Composable
internal fun SectionHeaderDashboardCard(item: SectionHeaderDashboardCardItem) {
    Text(
        text = stringResource(item.titleRes),
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 2.dp),
    )
}

@Preview2
@Composable
private fun SectionHeaderDashboardCardPreview() {
    PreviewWrapper {
        SectionHeaderDashboardCard(
            item = SectionHeaderDashboardCardItem(
                titleRes = com.kmtech.spacetidy.R.string.dashboard_section_clean,
            ),
        )
    }
}
