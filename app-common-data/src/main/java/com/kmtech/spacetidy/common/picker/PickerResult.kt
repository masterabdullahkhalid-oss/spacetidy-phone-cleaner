package com.kmtech.spacetidy.common.picker

import android.os.Parcelable
import com.kmtech.spacetidy.common.files.APath
import kotlinx.parcelize.Parcelize

@Parcelize
data class PickerResult(
    val selectedPaths: Set<APath>,
) : Parcelable
