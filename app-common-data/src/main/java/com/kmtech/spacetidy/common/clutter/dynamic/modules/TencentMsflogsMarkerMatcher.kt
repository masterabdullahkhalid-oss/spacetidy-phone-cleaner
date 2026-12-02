package com.kmtech.spacetidy.common.clutter.dynamic.modules

import dagger.Binds
import dagger.Module
import dagger.Reusable
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import com.kmtech.spacetidy.common.areas.DataArea
import com.kmtech.spacetidy.common.clutter.MarkerSource
import com.kmtech.spacetidy.common.clutter.dynamic.NestedPackageV2Matcher
import javax.inject.Inject

@Reusable
class TencentMsflogsMarkerMatcher @Inject constructor() : NestedPackageV2Matcher(
    DataArea.Type.SDCARD,
    listOf("tencent", "msflogs"),
    setOf(Regex("^(?>tencent/msflogs/((?:\\w+/){2}\\w+))$", RegexOption.IGNORE_CASE)),
    emptySet(),
    emptySet(),
    Converter.PackagePathConverter()
) {
    override fun toString(): String = "TencentEncryptedLogsMarkerSource"

    @Module @InstallIn(SingletonComponent::class)
    abstract class DIM {
        @Binds @IntoSet abstract fun source(source: TencentMsflogsMarkerMatcher): MarkerSource
    }
}