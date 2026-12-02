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
import com.kmtech.spacetidy.common.debug.logging.logTag
import com.kmtech.spacetidy.common.files.GatewaySwitch
import com.kmtech.spacetidy.common.forensics.FileForensics
import com.kmtech.spacetidy.corpsefinder.R
import com.kmtech.spacetidy.corpsefinder.core.CorpseFinderSettings
import com.kmtech.spacetidy.exclusion.core.ExclusionManager
import javax.inject.Inject
import javax.inject.Provider


@Reusable
class AppSourcePrivateCorpseFilter @Inject constructor(
    areaManager: DataAreaManager,
    gatewaySwitch: GatewaySwitch,
    fileForensics: FileForensics,
    corpseFinderSettings: CorpseFinderSettings,
    exclusionManager: ExclusionManager,
) : StandardCorpseFilter(
    filterTag = TAG,
    areaType = DataArea.Type.APP_APP_PRIVATE,
    defaultProgressLabel = R.string.corpsefinder_filter_appsource_private_label,
    scanProgressLabel = R.string.corpsefinder_filter_appsource_private_label,
    capabilityPolicy = CapabilityPolicy.AlwaysRoot,
    // TODO needs to be checked on more rooted ROMs
    // https://github.com/d4rken-org/sdmaid-se/issues/1612
    // Have not seen this on API35+ yet
    apiBailAt = 35,
    areaManager = areaManager,
    gatewaySwitch = gatewaySwitch,
    fileForensics = fileForensics,
    corpseFinderSettings = corpseFinderSettings,
    exclusionManager = exclusionManager,
) {

    @Reusable
    class Factory @Inject constructor(
        private val settings: CorpseFinderSettings,
        private val filterProvider: Provider<AppSourcePrivateCorpseFilter>
    ) : CorpseFilter.Factory {
        override suspend fun isEnabled(): Boolean = settings.filterAppSourcePrivateEnabled.value()
        override suspend fun create(): CorpseFilter = filterProvider.get()
    }

    @InstallIn(SingletonComponent::class)
    @Module
    abstract class DIM {
        @Binds @IntoSet abstract fun mod(mod: Factory): CorpseFilter.Factory
    }

    companion object {
        val TAG: String = logTag("CorpseFinder", "Filter", "App", "Source", "Private")
    }
}
