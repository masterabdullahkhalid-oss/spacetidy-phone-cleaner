package com.kmtech.spacetidy.corpsefinder.core.filter

import androidx.annotation.StringRes
import com.kmtech.spacetidy.common.areas.DataArea
import com.kmtech.spacetidy.common.areas.DataAreaManager
import com.kmtech.spacetidy.common.areas.currentAreas
import com.kmtech.spacetidy.common.ca.toCaString
import com.kmtech.spacetidy.common.datastore.value
import com.kmtech.spacetidy.common.debug.logging.Logging.Priority.INFO
import com.kmtech.spacetidy.common.debug.logging.Logging.Priority.WARN
import com.kmtech.spacetidy.common.debug.logging.asLog
import com.kmtech.spacetidy.common.debug.logging.log
import com.kmtech.spacetidy.common.files.APath
import com.kmtech.spacetidy.common.files.GatewaySwitch
import com.kmtech.spacetidy.common.files.ReadException
import com.kmtech.spacetidy.common.files.listFiles
import com.kmtech.spacetidy.common.files.local.LocalGateway
import com.kmtech.spacetidy.common.forensics.FileForensics
import com.kmtech.spacetidy.common.forensics.OwnerInfo
import com.kmtech.spacetidy.common.hasApiLevel
import com.kmtech.spacetidy.common.progress.Progress
import com.kmtech.spacetidy.common.progress.updateProgressCount
import com.kmtech.spacetidy.common.progress.updateProgressPrimary
import com.kmtech.spacetidy.common.progress.updateProgressSecondary
import com.kmtech.spacetidy.corpsefinder.core.Corpse
import com.kmtech.spacetidy.corpsefinder.core.CorpseFinderSettings
import com.kmtech.spacetidy.exclusion.core.ExclusionManager
import com.kmtech.spacetidy.exclusion.core.pathExclusions
import com.kmtech.spacetidy.exclusion.core.types.PathExclusionIndex
import com.kmtech.spacetidy.main.core.SDMTool

/**
 * The scan skeleton shared by the filters that check the top level content of a single data area:
 * gate on the gateway's capabilities, list each area, drop excluded paths, hand the rest to
 * [filterCandidates].
 *
 * [DalvikCorpseFilter] is not one of these, it walks two areas in one scan.
 */
abstract class StandardCorpseFilter(
    private val filterTag: String,
    private val areaType: DataArea.Type,
    @param:StringRes private val defaultProgressLabel: Int,
    @param:StringRes private val scanProgressLabel: Int,
    private val capabilityPolicy: CapabilityPolicy,
    /** Skip the scan entirely from this API level on, for areas that no longer exist. */
    private val apiBailAt: Int? = null,
    /** Scan but withhold the findings from this API level on, see [CorpseFilter.untestedApiCeiling]. */
    untestedFromApi: Int? = null,
    private val indeterminateWhileListing: Boolean = false,
    private val excludedNames: Set<String> = emptySet(),
    private val onOwnerFound: ((OwnerInfo) -> Unit)? = null,
    private val areaManager: DataAreaManager,
    private val gatewaySwitch: GatewaySwitch,
    private val fileForensics: FileForensics,
    private val corpseFinderSettings: CorpseFinderSettings,
    private val exclusionManager: ExclusionManager,
) : CorpseFilter(filterTag, Progress.Data(primary = defaultProgressLabel.toCaString())) {

    final override val untestedApiCeiling: Int? = untestedFromApi

    /** What the [LocalGateway] has to offer before a scan makes sense. */
    sealed interface CapabilityPolicy {
        /** No gateway is needed at all. */
        data object None : CapabilityPolicy

        data object AlwaysRoot : CapabilityPolicy

        data class RootFromApi(val api: Int) : CapabilityPolicy

        data class RootOrAdbFromApi(val api: Int) : CapabilityPolicy
    }

    final override suspend fun doScan(): Collection<Corpse> {
        log(filterTag) { "Scanning..." }

        if (!hasRequiredCapabilities()) return emptySet()

        if (apiBailAt != null && hasApiLevel(apiBailAt)) {
            log(filterTag, WARN) { "Area is no longer used from API $apiBailAt on, skipping." }
            return emptySet()
        }

        updateProgressPrimary(scanProgressLabel)

        val exclusionIndex = PathExclusionIndex(exclusionManager.pathExclusions(SDMTool.Type.CORPSEFINDER))

        return areaManager.currentAreas()
            .filter { it.type == areaType }
            .map { area ->
                updateProgressSecondary {
                    it.getString(com.kmtech.spacetidy.common.R.string.general_progress_processing_x, area.label.get(it))
                }
                if (indeterminateWhileListing) updateProgressCount(Progress.Count.Indeterminate())

                log(filterTag) { "Reading $area" }
                val listing = try {
                    area.path.listFiles(gatewaySwitch)
                } catch (e: ReadException) {
                    log(filterTag, WARN) { "Skipping unreadable area $area: ${e.asLog()}" }
                    emptyList()
                }
                val topLevelContents = listing
                    .filter { path ->
                        val isExcluded = exclusionIndex.matches(path)
                        if (isExcluded) log(filterTag, INFO) { "Excluded due to path exclusion: $path" }
                        !isExcluded
                    }

                log(filterTag) { "Filtering $area" }
                doFilter(topLevelContents)
            }
            .flatten()
    }

    private suspend fun hasRequiredCapabilities(): Boolean = when (val policy = capabilityPolicy) {
        is CapabilityPolicy.None -> true

        is CapabilityPolicy.AlwaysRoot -> {
            val gateway = gatewaySwitch.getGateway(APath.PathType.LOCAL) as LocalGateway
            if (gateway.hasRoot()) {
                true
            } else {
                log(filterTag) { "LocalGateway has no root, skipping." }
                false
            }
        }

        is CapabilityPolicy.RootFromApi -> {
            val gateway = gatewaySwitch.getGateway(APath.PathType.LOCAL) as LocalGateway
            if (hasApiLevel(policy.api) && !gateway.hasRoot()) {
                log(filterTag) { "LocalGateway has no root, skipping public data on Android 13" }
                false
            } else {
                true
            }
        }

        is CapabilityPolicy.RootOrAdbFromApi -> {
            val gateway = gatewaySwitch.getGateway(APath.PathType.LOCAL) as LocalGateway
            if (hasApiLevel(policy.api) && !gateway.hasRoot() && !gateway.hasAdb()) {
                log(filterTag) { "LocalGateway has no root/adb, skipping public data on Android 13+" }
                false
            } else {
                true
            }
        }
    }

    private suspend fun doFilter(candidates: Collection<APath>): Collection<Corpse> = filterCandidates(
        candidates = candidates,
        areaType = areaType,
        filterType = this::class,
        includeRiskKeeper = corpseFinderSettings.includeRiskKeeper.value(),
        includeRiskCommon = corpseFinderSettings.includeRiskCommon.value(),
        tag = filterTag,
        progress = this,
        gatewaySwitch = gatewaySwitch,
        fileForensics = fileForensics,
        shouldExcludeCandidate = { shouldExcludeCandidate(it) },
        onOwnerFound = onOwnerFound,
    )

    private fun shouldExcludeCandidate(path: APath): Boolean = excludedNames.contains(path.name)
}
