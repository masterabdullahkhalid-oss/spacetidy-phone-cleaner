package com.kmtech.spacetidy.common.forensics.csi.source.tools//package eu.thedarken.sdm.tools.forensics.csi.appapp

import dagger.Binds
import dagger.Module
import dagger.Reusable
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import com.kmtech.spacetidy.common.debug.logging.asLog
import com.kmtech.spacetidy.common.debug.logging.log
import com.kmtech.spacetidy.common.debug.logging.logTag
import com.kmtech.spacetidy.common.files.GatewaySwitch
import com.kmtech.spacetidy.common.files.listFiles
import com.kmtech.spacetidy.common.forensics.AreaInfo
import com.kmtech.spacetidy.common.forensics.Owner
import com.kmtech.spacetidy.common.forensics.csi.source.AppSourceCheck
import com.kmtech.spacetidy.common.hasApiLevel
import com.kmtech.spacetidy.common.pkgs.toPkgId
import javax.inject.Inject

/**
 * Android 11
 * Match a subdir and parse it to a packagename
 * /data/app/~~es531jiysQU2KzlT50xW5g==/eu.thedarken.sdm-EAWVrZpVQXlEsYjs52qyBQ==/base.apk
 */
@Reusable
class SubDirToPkgCheck @Inject constructor(
    private val gatewaySwitch: GatewaySwitch
) : AppSourceCheck {
    override suspend fun process(areaInfo: AreaInfo): AppSourceCheck.Result {
        if (!hasApiLevel(30)) return AppSourceCheck.Result()

        val potPkgNames = areaInfo.prefixFreeSegments
        if (potPkgNames.isEmpty()) return AppSourceCheck.Result()

        val topDir = potPkgNames[0]
        val topDirmatches = ANDROID11_TOPDIR.matches(topDir)

        if (!topDirmatches) return AppSourceCheck.Result()

        // For Android 11+ double-hash pattern, we can directly use the second segment if we have it, otherwise fall back to filesystem listing
        val subDir = if (potPkgNames.size >= 2) {
            potPkgNames[1]
        } else {
            try {
                val subDirContent = areaInfo.file.listFiles(gatewaySwitch)
                subDirContent.singleOrNull()?.name ?: return AppSourceCheck.Result()
            } catch (e: Exception) {
                log(TAG) { "Failed to list subdir for ${areaInfo.file}: ${e.asLog()}" }
                return AppSourceCheck.Result()
            }
        }

        val owners = ANDROID11_SUBDIR.matchEntire(subDir)
            ?.groupValues?.get(1)
            ?.let { setOf(Owner(it.toPkgId(), areaInfo.userHandle)) }
            ?: emptySet()

        return AppSourceCheck.Result(owners)
    }

    @Module @InstallIn(SingletonComponent::class)
    abstract class DIM {
        @Binds @IntoSet abstract fun mod(mod: SubDirToPkgCheck): AppSourceCheck
    }

    companion object {
        private val ANDROID11_TOPDIR by lazy { Regex("^(~~.+?==)\$") }
        private val ANDROID11_SUBDIR by lazy { Regex("^([\\w.\\-]+)-[a-zA-Z0-9=_-]{24}$") }
        val TAG: String = logTag("CSI", "App", "Tools", "SubDirToPkgCheck")
    }
}