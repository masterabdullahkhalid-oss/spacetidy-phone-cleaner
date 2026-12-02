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
import java.util.*
import javax.inject.Inject

@Reusable
class EveryplayMarkerMatcher @Inject constructor() : NestedPackageMatcher(
    DataArea.Type.SDCARD,
    listOf(".EveryplayCache"),
    setOf(".nomedia", "images", "videos")
) {
    override fun toString(): String = "EveryplayMarkerSource"

    @Module @InstallIn(SingletonComponent::class)
    abstract class DIM {
        @Binds @IntoSet abstract fun source(source: EveryplayMarkerMatcher): MarkerSource
    }
}