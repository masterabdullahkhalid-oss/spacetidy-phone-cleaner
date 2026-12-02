package com.kmtech.spacetidy.stats.core.backup

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import com.kmtech.spacetidy.common.backup.ConfigBackupContributor
import com.kmtech.spacetidy.common.backup.DataStoreSettingsBackupContributor
import com.kmtech.spacetidy.stats.core.StatsSettings
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StatsSettingsBackupContributor @Inject constructor(
    settings: StatsSettings,
) : DataStoreSettingsBackupContributor(settings.dataStore) {
    override val key = "stats"
}

@Module
@InstallIn(SingletonComponent::class)
abstract class StatsSettingsBackupModule {
    @Binds
    @IntoSet
    abstract fun bind(c: StatsSettingsBackupContributor): ConfigBackupContributor
}
