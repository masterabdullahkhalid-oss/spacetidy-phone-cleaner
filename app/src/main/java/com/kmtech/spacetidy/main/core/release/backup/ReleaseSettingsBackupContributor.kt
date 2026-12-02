package com.kmtech.spacetidy.main.core.release.backup

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import com.kmtech.spacetidy.common.backup.ConfigBackupContributor
import com.kmtech.spacetidy.common.backup.DataStoreSettingsBackupContributor
import com.kmtech.spacetidy.main.core.release.ReleaseSettings
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ReleaseSettingsBackupContributor @Inject constructor(
    settings: ReleaseSettings,
) : DataStoreSettingsBackupContributor(settings.dataStore) {
    override val key = "release"
}

@Module
@InstallIn(SingletonComponent::class)
abstract class ReleaseSettingsBackupModule {
    @Binds
    @IntoSet
    abstract fun bind(c: ReleaseSettingsBackupContributor): ConfigBackupContributor
}
