package com.kmtech.spacetidy.deduplicator.core.backup

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import com.kmtech.spacetidy.common.backup.ConfigBackupContributor
import com.kmtech.spacetidy.common.backup.DataStoreSettingsBackupContributor
import com.kmtech.spacetidy.deduplicator.core.DeduplicatorSettings
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DeduplicatorSettingsBackupContributor @Inject constructor(
    settings: DeduplicatorSettings,
) : DataStoreSettingsBackupContributor(settings.dataStore) {
    override val key = "deduplicator"
}

@Module
@InstallIn(SingletonComponent::class)
abstract class DeduplicatorSettingsBackupModule {
    @Binds
    @IntoSet
    abstract fun bind(c: DeduplicatorSettingsBackupContributor): ConfigBackupContributor
}
