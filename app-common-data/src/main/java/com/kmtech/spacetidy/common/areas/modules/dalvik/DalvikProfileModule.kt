package com.kmtech.spacetidy.common.areas.modules.dalvik

import dagger.Binds
import dagger.Module
import dagger.Reusable
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import com.kmtech.spacetidy.common.areas.DataArea
import com.kmtech.spacetidy.common.areas.hasFlags
import com.kmtech.spacetidy.common.areas.modules.DataAreaModule
import com.kmtech.spacetidy.common.debug.logging.Logging.Priority.INFO
import com.kmtech.spacetidy.common.debug.logging.log
import com.kmtech.spacetidy.common.debug.logging.logTag
import com.kmtech.spacetidy.common.files.APath
import com.kmtech.spacetidy.common.files.GatewaySwitch
import com.kmtech.spacetidy.common.files.canRead
import com.kmtech.spacetidy.common.files.local.LocalGateway
import com.kmtech.spacetidy.common.files.local.LocalPath
import com.kmtech.spacetidy.common.user.UserManager2
import javax.inject.Inject

@Reusable
class DalvikProfileModule @Inject constructor(
    private val userManager2: UserManager2,
    private val gatewaySwitch: GatewaySwitch,
) : DataAreaModule {

    // Unused since Android 16 (API36), "art-profiles" are now under `/data/misc/profiles`
    override suspend fun secondPass(firstPass: Collection<DataArea>): Collection<DataArea> {
        val gateway = gatewaySwitch.getGateway(APath.PathType.LOCAL) as LocalGateway

        if (!gateway.hasRoot()) {
            log(TAG, INFO) { "LocalGateway has no root, skipping." }
            return emptySet()
        }

        val possibleLocation = mutableSetOf<LocalPath>()

        firstPass
            .filter { it.type == DataArea.Type.DATA }
            .filter { it.hasFlags(DataArea.Flag.PRIMARY) }
            .map { LocalPath.build(it.path as LocalPath, "dalvik-cache", "profiles") }
            .run { possibleLocation.addAll(this) }

        firstPass
            .filter { it.type == DataArea.Type.DOWNLOAD_CACHE }
            .map { LocalPath.build(it.path as LocalPath, "dalvik-cache", "profiles") }
            .run { possibleLocation.addAll(this) }

        return possibleLocation
            .filter { gateway.exists(it, mode = LocalGateway.Mode.ROOT) }
            .map {
                DataArea(
                    type = DataArea.Type.DALVIK_PROFILE,
                    path = it,
                    userHandle = userManager2.systemUser().handle,
                )
            }
            .filter {
                val canRead = it.path.canRead(gatewaySwitch)
                if (!canRead) log(TAG) { "Can't read $it" }
                canRead
            }
    }

    @Module @InstallIn(SingletonComponent::class)
    abstract class DIM {
        @Binds @IntoSet abstract fun mod(mod: DalvikProfileModule): DataAreaModule
    }

    companion object {
        val TAG: String = logTag("DataArea", "Module", "DalvikProfile")
    }
}