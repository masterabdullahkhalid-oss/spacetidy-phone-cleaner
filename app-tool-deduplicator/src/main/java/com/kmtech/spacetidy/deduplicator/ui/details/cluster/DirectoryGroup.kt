package com.kmtech.spacetidy.deduplicator.ui.details.cluster

import com.kmtech.spacetidy.common.files.Segments
import com.kmtech.spacetidy.common.files.joinSegments
import com.kmtech.spacetidy.deduplicator.core.Duplicate

/**
 * Represents a group of duplicates that share the same parent directory.
 * Used in directory view mode to organize duplicates by folder location.
 */
data class DirectoryGroup(
    val parentSegments: Segments,
    val duplicates: List<Duplicate>,
) {
    val identifier: Id
        get() = Id(parentSegments.joinSegments())

    val count: Int
        get() = duplicates.size

    val totalSize: Long
        get() = duplicates.sumOf { it.size }

    data class Id(val value: String)
}
