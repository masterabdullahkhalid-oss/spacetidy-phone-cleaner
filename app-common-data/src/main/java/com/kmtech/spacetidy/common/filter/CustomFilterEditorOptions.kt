package com.kmtech.spacetidy.common.filter

import android.os.Parcelable
import com.kmtech.spacetidy.common.areas.DataArea
import com.kmtech.spacetidy.common.sieve.NameCriterium
import com.kmtech.spacetidy.common.sieve.SegmentCriterium
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

@Serializable
@Parcelize
data class CustomFilterEditorOptions(
    val areas: Set<DataArea.Type>? = null,
    val label: String? = null,
    val pathCriteria: Set<SegmentCriterium>? = null,
    val nameCriteria: Set<NameCriterium>? = null,
    val saveAsEnabled: Boolean = false,
) : Parcelable