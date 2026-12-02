package com.kmtech.spacetidy.common.adb.backup

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import com.kmtech.spacetidy.common.adb.AdbSettings
import com.kmtech.spacetidy.common.backup.ConfigBackupContributor
import com.kmtech.spacetidy.common.backup.DataStoreSettingsBackupContributor
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AdbSettingsBackupContributor @Inject constructor(
    settings: AdbSettings,
) : DataStoreSettingsBackupContributor(settings.dataStore) {
    override val key = "adb"
}

@Module
@InstallIn(SingletonComponent::class)
abstract class AdbSettingsBackupModule {
    @Binds
    @IntoSet
    abstract fun bind(c: AdbSettingsBackupContributor): ConfigBackupContributor
}
