package com.kmtech.spacetidy.analyzer.core.content

import android.os.Parcelable
import com.kmtech.spacetidy.common.ca.CaString
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable
import java.util.UUID

data class ContentGroup(
    val id: Id = Id(),
    val label: CaString?,
    val contents: Collection<ContentItem> = emptyList(),
) {

    val groupSize: Long
        get() = contents.sumOf { it.size ?: 0L }

    @Serializable
    @Parcelize
    data class Id(val value: String = UUID.randomUUID().toString()) : Parcelable
}
