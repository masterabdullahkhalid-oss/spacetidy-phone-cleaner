package com.kmtech.spacetidy.common.picker

import com.kmtech.spacetidy.common.areas.DataArea
import com.kmtech.spacetidy.common.files.APathLookup

data class PickerItem(
    val lookup: APathLookup<*>,
    val parent: PickerItem?,
    val dataArea: DataArea,
    val selected: Boolean,
    val selectable: Boolean,
)