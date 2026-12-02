package com.kmtech.spacetidy.common.areas.modules

import com.kmtech.spacetidy.common.areas.DataArea

interface DataAreaModule {

    suspend fun firstPass(): Collection<DataArea> = emptySet()

    suspend fun secondPass(firstPass: Collection<DataArea>): Collection<DataArea> = emptySet()
}