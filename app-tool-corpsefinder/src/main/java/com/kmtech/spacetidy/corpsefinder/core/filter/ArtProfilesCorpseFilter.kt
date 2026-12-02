package com.kmtech.spacetidy.corpsefinder.core.filter

import dagger.Binds
import dagger.Module
import dagger.Reusable
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import com.kmtech.spacetidy.common.areas.DataArea
import com.kmtech.spacetidy.common.areas.DataAreaManager
import com.kmtech.spacetidy.common.datastore.value
import com.kmtech.spacetidy.common.debug.logging.log
import com.kmtech.spacetidy.common.debug.logging.logTag
import com.kmtech.spacetidy.common.files.GatewaySwitch
import com.kmtech.spacetidy.common.forensics.FileForensics
import com.kmtech.spacetidy.corpsefinder.R
import com.kmtech.spacetidy.corpsefinder.core.CorpseFinderSettings
import com.kmtech.spacetidy.exclusion.core.ExclusionManager
import javax.inject.Inject
import javax.inject.Provider

@Reusable
class ArtProfilesCorpseFilter @Inject constructor(
    areaManager: DataAreaManager,
    gatewaySwitch: GatewaySwitch,
    fileForensics: FileForensics,
    corpseFinderSettings: CorpseFinderSettings,
    exclusionManager: ExclusionManager,
) : StandardCorpseFilter(
    filterTag = TAG,
    areaType = DataArea.Type.ART_PROFILE,
    // Idle progress shows the Dalvik label, the scan itself is labeled as ART profiles.
    defaultProgressLabel = R.string.corpsefinder_filter_dalvik_label,
    scanProgressLabel = R.string.corpsefinder_filter_artprofiles_label,
    capabilityPolicy = CapabilityPolicy.AlwaysRoot,
    untestedFromApi = 37,
    indeterminateWhileListing = true,
    onOwnerFound = { log(TAG) { "$it" } },
    areaManager = areaManager,
    gatewaySwitch = gatewaySwitch,
    fileForensics = fileForensics,
    corpseFinderSettings = corpseFinderSettings,
    exclusionManager = exclusionManager,
) {

    @Reusable
    class Factory @Inject constructor(
        private val settings: CorpseFinderSettings,
        private val filterProvider: Provider<ArtProfilesCorpseFilter>
    ) : CorpseFilter.Factory {
        override suspend fun isEnabled(): Boolean = settings.filterArtProfilesEnabled.value()
        override suspend fun create(): CorpseFilter = filterProvider.get()
    }

    @InstallIn(SingletonComponent::class)
    @Module
    abstract class DIM {
        @Binds @IntoSet abstract fun mod(mod: Factory): CorpseFilter.Factory
    }

    companion object {
        val TAG: String = logTag("CorpseFinder", "Filter", "ArtProfiles")
    }
}
