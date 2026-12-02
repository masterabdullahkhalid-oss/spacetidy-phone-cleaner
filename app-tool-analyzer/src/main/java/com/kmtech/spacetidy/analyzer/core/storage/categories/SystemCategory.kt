package com.kmtech.spacetidy.analyzer.core.storage.categories

import com.kmtech.spacetidy.analyzer.core.content.ContentGroup
import com.kmtech.spacetidy.common.storage.StorageId

data class SystemCategory(
    override val storageId: StorageId,
    override val groups: Collection<ContentGroup>,
    val spaceUsedOverride: Long? = null,
    val isBrowsable: Boolean = false,
    val isDeepScanned: Boolean = false,
) : ContentCategory {
    override val spaceUsed: Long
        get() = spaceUsedOverride ?: groups.sumOf { it.groupSize }
}