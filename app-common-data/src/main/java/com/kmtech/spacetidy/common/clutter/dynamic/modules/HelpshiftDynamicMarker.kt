package com.kmtech.spacetidy.common.clutter.dynamic.modules

import dagger.Binds
import dagger.Module
import dagger.Reusable
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import com.kmtech.spacetidy.common.areas.DataArea
import com.kmtech.spacetidy.common.clutter.MarkerSource
import com.kmtech.spacetidy.common.clutter.dynamic.NestedPackageMatcher
import javax.inject.Inject

@Reusable
class HelpshiftDynamicMarker @Inject constructor() : NestedPackageMatcher(
    DataArea.Type.SDCARD,
    listOf(".backups"),
    setOf(".nomedia")
) {
    override fun toString(): String = "HelpshiftDynamicMarker"

    @Module @InstallIn(SingletonComponent::class)
    abstract class DIM {
        @Binds @IntoSet abstract fun source(source: HelpshiftDynamicMarker): MarkerSource
    }
}