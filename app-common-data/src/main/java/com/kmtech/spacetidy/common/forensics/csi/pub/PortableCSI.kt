package com.kmtech.spacetidy.common.forensics.csi.pub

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
import com.kmtech.spacetidy.common.files.isAncestorOf
import com.kmtech.spacetidy.common.forensics.AreaInfo
import com.kmtech.spacetidy.common.forensics.CSIProcessor
import com.kmtech.spacetidy.common.forensics.csi.LocalCSIProcessor
import javax.inject.Inject

@Reusable
class PortableCSI @Inject constructor(
    private val areaManager: DataAreaManager,
) : LocalCSIProcessor {

    override suspend fun hasJurisdiction(type: DataArea.Type): Boolean = type == DataArea.Type.PORTABLE

    override suspend fun identifyArea(target: APath): AreaInfo? = areaManager.currentAreas()
        .filter { it.type == DataArea.Type.PORTABLE }
        .firstOrNull { area -> area.path.isAncestorOf(target) }
        ?.let {
            AreaInfo(
                dataArea = it,
                file = target,
                prefix = it.path,
                isBlackListLocation = false,
            )
        }

    @Module @InstallIn(SingletonComponent::class)
    abstract class DIM {
        @Binds @IntoSet abstract fun mod(mod: PortableCSI): CSIProcessor
    }

    companion object {
        val TAG: String = logTag("CSI", "Portable")
    }
}