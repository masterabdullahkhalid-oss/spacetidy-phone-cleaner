package com.kmtech.spacetidy.systemcleaner.core

import androidx.compose.ui.graphics.vector.ImageVector
import com.kmtech.spacetidy.common.ca.CaString
import com.kmtech.spacetidy.systemcleaner.core.filter.FilterIdentifier
import com.kmtech.spacetidy.systemcleaner.core.filter.SystemCleanerFilter

data class FilterContent(
    val identifier: FilterIdentifier,
    val icon: ImageVector,
    val label: CaString,
    val description: CaString,
    val items: Collection<SystemCleanerFilter.Match>
) {
    val size: Long
        get() = items.sumOf { it.lookup.size }
}
