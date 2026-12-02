package com.kmtech.spacetidy.corpsefinder.core.filter

import android.content.Context
import dagger.Binds
import dagger.Module
import dagger.Reusable
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import com.kmtech.spacetidy.corpsefinder.R
import com.kmtech.spacetidy.common.areas.DataArea
import com.kmtech.spacetidy.common.areas.DataAreaManager
import com.kmtech.spacetidy.common.areas.currentAreas
import com.kmtech.spacetidy.common.ca.toCaString
import com.kmtech.spacetidy.common.datastore.value
import com.kmtech.spacetidy.common.debug.logging.Logging.Priority.INFO
import com.kmtech.spacetidy.common.debug.logging.log
import com.kmtech.spacetidy.common.debug.logging.logTag
import com.kmtech.spacetidy.common.files.APath
import com.kmtech.spacetidy.common.files.GatewaySwitch
import com.kmtech.spacetidy.common.files.listFiles
import com.kmtech.spacetidy.common.files.local.LocalGateway
import com.kmtech.spacetidy.common.forensics.FileForensics
import com.kmtech.spacetidy.common.pkgs.getSharedLibraries2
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
import javax.inject.Inject
import javax.inject.Provider

@Reusable
class DalvikCorpseFilter @Inject constructor(
    @ApplicationContext private val context: Context,
    private val areaManager: DataAreaManager,
    private val gatewaySwitch: GatewaySwitch,
    private val fileForensics: FileForensics,
    private val corpseFinderSettings: CorpseFinderSettings,
    private val exclusionManager: ExclusionManager,
) : CorpseFilter(TAG, Progress.Data(primary = R.string.corpsefinder_filter_dalvik_label.toCaString())) {

    // https://github.com/d4rken-org/sdmaid-se/issues/1612
    // https://github.com/d4rken-org/sdmaid-se/issues/1896
    override val untestedApiCeiling: Int = 37

    override suspend fun doScan(): Collection<Corpse> {
        log(TAG) { "Scanning..." }

        val gateway = gatewaySwitch.getGateway(APath.PathType.LOCAL) as LocalGateway

        if (!gateway.hasRoot()) {
            log(TAG) { "LocalGateway has no root, skipping." }
            return emptySet()
        }

        updateProgressPrimary(R.string.corpsefinder_filter_dalvik_label)

        val includeRiskKeeper: Boolean = corpseFinderSettings.includeRiskKeeper.value()
        val includeRiskCommon: Boolean = corpseFinderSettings.includeRiskCommon.value()

        val areas = areaManager.currentAreas()

        val exclusionIndex = PathExclusionIndex(exclusionManager.pathExclusions(SDMTool.Type.CORPSEFINDER))

        // Android 16 (API36) uses a new structure for Dalvik profiles in /data/misc/profiles (covered by another filter)
        val profileCorpses = areas
            .filter { it.type == DataArea.Type.DALVIK_PROFILE }
            .map { area ->
                updateProgressSecondary {
                    it.getString(com.kmtech.spacetidy.common.R.string.general_progress_processing_x, area.label.get(it))
                }
                updateProgressCount(Progress.Count.Indeterminate())

                log(TAG) { "Reading $area" }
                area.path
                    .listFiles(gatewaySwitch)
                    .filter { path ->
                        val isExcluded = exclusionIndex.matches(path)
                        if (isExcluded) log(TAG, INFO) { "Excluded due to path exclusion: $path" }
                        !isExcluded
                    }
            }
            .map { profilesToCheck ->
                updateProgressSecondary(com.kmtech.spacetidy.common.R.string.general_progress_filtering)
                doFilterDalvikProfiles(profilesToCheck, includeRiskKeeper, includeRiskCommon)
            }
            .flatten()

        val dalvikCorpses = areas
            .filter { it.type == DataArea.Type.DALVIK_DEX }
            .map { area ->
                updateProgressSecondary {
                    it.getString(com.kmtech.spacetidy.common.R.string.general_progress_processing_x, area.label.get(it))
                }
                updateProgressCount(Progress.Count.Indeterminate())

                log(TAG) { "Reading $area" }
                area.path
                    .listFiles(gatewaySwitch)
                    .filter { path ->
                        val isExcluded = exclusionIndex.matches(path)
                        if (isExcluded) log(TAG, INFO) { "Excluded due to path exclusion: $path" }
                        !isExcluded
                    }
            }
            .map { dalvikFilesToCheck ->
                updateProgressSecondary(com.kmtech.spacetidy.common.R.string.general_progress_filtering)
                doFilterOdex(dalvikFilesToCheck, includeRiskKeeper, includeRiskCommon)
            }
            .flatten()

        return checkForLibs(profileCorpses + dalvikCorpses)
    }

    private fun checkForLibs(corpses: Collection<Corpse>): Collection<Corpse> {
        val libNames = context.packageManager.getSharedLibraries2(0).map { it.name }

        return corpses
            .filter { corpse ->
                val match = corpse.ownerInfo.owners.find { libNames.contains(it.pkgId.name) }
                if (match != null) log(TAG) { "Ignoring corpse due to library match: $corpse with $match" }
                match == null
            }
    }

    private suspend fun doFilterDalvikProfiles(
        profileItems: Collection<APath>,
        includeRiskKeeper: Boolean,
        includeRiskCommon: Boolean,
    ): Collection<Corpse> {
        log(TAG) { "doFilterDalvikProfiles(${profileItems.size}, keeper=$includeRiskKeeper, common=$includeRiskCommon)" }
        return filterCandidates(
            candidates = profileItems,
            areaType = DataArea.Type.DALVIK_PROFILE,
            filterType = this::class,
            includeRiskKeeper = includeRiskKeeper,
            includeRiskCommon = includeRiskCommon,
            tag = TAG,
            progress = this,
            gatewaySwitch = gatewaySwitch,
            fileForensics = fileForensics,
        )
    }

    private suspend fun doFilterOdex(
        dalvikItems: Collection<APath>,
        includeRiskKeeper: Boolean,
        includeRiskCommon: Boolean,
    ): Collection<Corpse> {
        log(TAG) { "doFilterOdex(${dalvikItems.size}, keeper=$includeRiskKeeper, common=$includeRiskCommon)" }
        return filterCandidates(
            candidates = dalvikItems,
            areaType = DataArea.Type.DALVIK_DEX,
            filterType = this::class,
            includeRiskKeeper = includeRiskKeeper,
            includeRiskCommon = includeRiskCommon,
            tag = TAG,
            progress = this,
            gatewaySwitch = gatewaySwitch,
            fileForensics = fileForensics,
        )
    }

    @Reusable
    class Factory @Inject constructor(
        private val settings: CorpseFinderSettings,
        private val filterProvider: Provider<DalvikCorpseFilter>
    ) : CorpseFilter.Factory {
        override suspend fun isEnabled(): Boolean = settings.filterDalvikCacheEnabled.value()
        override suspend fun create(): CorpseFilter = filterProvider.get()
    }

    @InstallIn(SingletonComponent::class)
    @Module
    abstract class DIM {
        @Binds @IntoSet abstract fun mod(mod: Factory): CorpseFilter.Factory
    }

    companion object {
        val TAG: String = logTag("CorpseFinder", "Filter", "Dalvik")
    }
}
