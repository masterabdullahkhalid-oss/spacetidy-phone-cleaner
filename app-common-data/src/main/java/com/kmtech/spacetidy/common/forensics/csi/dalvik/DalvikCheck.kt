package com.kmtech.spacetidy.common.forensics.csi.dalvik

import com.kmtech.spacetidy.common.forensics.Owner

interface DalvikCheck {

    data class Result(
        val owners: Set<Owner> = emptySet(),
        val hasKnownUnknownOwner: Boolean = false,
    ) {
        fun isEmpty() = owners.isEmpty() && !hasKnownUnknownOwner
    }
}