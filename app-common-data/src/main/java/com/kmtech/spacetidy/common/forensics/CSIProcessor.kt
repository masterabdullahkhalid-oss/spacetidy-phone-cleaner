package com.kmtech.spacetidy.common.forensics

import com.kmtech.spacetidy.common.areas.DataArea
import com.kmtech.spacetidy.common.files.APath

interface CSIProcessor {

    suspend fun hasJurisdiction(type: DataArea.Type): Boolean

    suspend fun identifyArea(target: APath): AreaInfo?

    suspend fun findOwners(areaInfo: AreaInfo): Result

    data class Result(
        val owners: Set<Owner> = emptySet(),
        val hasKnownUnknownOwner: Boolean = false,
    )

}