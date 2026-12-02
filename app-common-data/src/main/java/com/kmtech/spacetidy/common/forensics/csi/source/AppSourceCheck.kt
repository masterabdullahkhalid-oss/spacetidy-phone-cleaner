package com.kmtech.spacetidy.common.forensics.csi.source

import com.kmtech.spacetidy.common.forensics.AreaInfo
import com.kmtech.spacetidy.common.forensics.Owner

interface AppSourceCheck {

    suspend fun process(areaInfo: AreaInfo): Result


    data class Result(
        val owners: Set<Owner> = emptySet(),
        val hasKnownUnknownOwner: Boolean = false,
    )
}