package com.kmtech.spacetidy.common.device

fun interface RomTypeProvider {
    suspend fun getRomType(): RomType
}
