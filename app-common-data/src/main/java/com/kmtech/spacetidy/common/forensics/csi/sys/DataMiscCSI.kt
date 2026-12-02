package com.kmtech.spacetidy.common.forensics.csi.sys

import dagger.Binds
import dagger.Module
import dagger.Reusable
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import com.kmtech.spacetidy.common.areas.DataArea
import com.kmtech.spacetidy.common.areas.DataAreaManager
import com.kmtech.spacetidy.common.areas.currentAreas
import com.kmtech.spacetidy.common.debug.logging.logTag
import com.kmtech.spacetidy.common.files.APath
import com.kmtech.spacetidy.common.files.child
import com.kmtech.spacetidy.common.files.isAncestorOf
import com.kmtech.spacetidy.common.forensics.AreaInfo
import com.kmtech.spacetidy.common.forensics.CSIProcessor
import com.kmtech.spacetidy.common.forensics.csi.LocalCSIProcessor
import com.kmtech.spacetidy.common.forensics.csi.dalvik.ArtProfileCSI
import javax.inject.Inject

@Reusable
class DataMiscCSI @Inject constructor(
    private val areaManager: DataAreaManager,
) : LocalCSIProcessor {
    override suspend fun hasJurisdiction(type: DataArea.Type): Boolean = type == DataArea.Type.DATA_MISC

    override suspend fun identifyArea(target: APath): AreaInfo? =
        areaManager.currentAreas()
            .filter { it.type == DataArea.Type.DATA_MISC }
            .filter { !it.path.child(ArtProfileCSI.BASE_SEGMENTS).isAncestorOf(target) }
            .mapNotNull { area ->
                if (!area.path.isAncestorOf(target)) return@mapNotNull null

                AreaInfo(
                    dataArea = area,
                    file = target,
                    prefix = area.path,
                    isBlackListLocation = false
                )
            }
            .singleOrNull()

    @Module @InstallIn(SingletonComponent::class)
    abstract class DIM {
        @Binds @IntoSet abstract fun mod(mod: DataMiscCSI): CSIProcessor
    }

    companion object {
        val TAG: String = logTag("CSI", "Data", "Misc")
    }
}