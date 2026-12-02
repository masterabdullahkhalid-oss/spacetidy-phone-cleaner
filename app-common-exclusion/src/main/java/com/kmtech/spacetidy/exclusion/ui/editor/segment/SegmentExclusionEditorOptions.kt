package com.kmtech.spacetidy.exclusion.ui.editor.segment

import android.os.Parcelable
import com.kmtech.spacetidy.common.files.Segments
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

@Serializable
@Parcelize
data class SegmentExclusionEditorOptions(
    val targetSegments: Segments? = null,
) : Parcelable