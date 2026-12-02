package com.kmtech.spacetidy.main.core.backup

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import com.kmtech.spacetidy.common.backup.ConfigBackupContributor
import com.kmtech.spacetidy.common.backup.DataStoreSettingsBackupContributor
import com.kmtech.spacetidy.main.core.motd.MotdSettings
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MotdSettingsBackupContributor @Inject constructor(
    settings: MotdSettings,
) : DataStoreSettingsBackupContributor(settings.dataStore) {
    override val key = "motd"
}

@Module
@InstallIn(SingletonComponent::class)
abstract class MotdSettingsBackupModule {
    @Binds
    @IntoSet
    abstract fun bind(c: MotdSettingsBackupContributor): ConfigBackupContributor
}
