package com.kmtech.spacetidy.common.forensics.csi.dalvik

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
import com.kmtech.spacetidy.common.files.segs
import com.kmtech.spacetidy.common.forensics.AreaInfo
import com.kmtech.spacetidy.common.forensics.CSIProcessor
import com.kmtech.spacetidy.common.forensics.csi.LocalCSIProcessor
import com.kmtech.spacetidy.common.forensics.csi.dalvik.tools.DirNameCheck
import javax.inject.Inject

@Reusable
class ArtProfileCSI @Inject constructor(
    private val areaManager: DataAreaManager,
    private val dirNameCheck: DirNameCheck,
) : LocalCSIProcessor {

    override suspend fun hasJurisdiction(type: DataArea.Type): Boolean = type == DataArea.Type.ART_PROFILE

    override suspend fun identifyArea(target: APath): AreaInfo? = areaManager.currentAreas()
        .filter { it.type == DataArea.Type.ART_PROFILE }
        .mapNotNull { area ->
            if (!area.path.isAncestorOf(target)) return@mapNotNull null

            AreaInfo(
                dataArea = area,
                file = target,
                prefix = area.path,
                isBlackListLocation = true
            )
        }
        .singleOrNull()

    override suspend fun findOwners(areaInfo: AreaInfo): CSIProcessor.Result {
        val result = dirNameCheck.process(areaInfo)

        return CSIProcessor.Result(
            owners = result.owners,
            hasKnownUnknownOwner = result.hasKnownUnknownOwner,
        )
    }

    @Module @InstallIn(SingletonComponent::class)
    abstract class DIM {
        @Binds @IntoSet abstract fun mod(mod: ArtProfileCSI): CSIProcessor
    }

    companion object {
        val TAG: String = logTag("CSI", "ArtProfile")
        val BASE_SEGMENTS = segs("profiles")
    }
}