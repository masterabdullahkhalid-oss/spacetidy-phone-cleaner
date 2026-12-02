package com.kmtech.spacetidy.appcontrol.core.backup

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import com.kmtech.spacetidy.appcontrol.core.AppControlSettings
import com.kmtech.spacetidy.common.backup.ConfigBackupContributor
import com.kmtech.spacetidy.common.backup.DataStoreSettingsBackupContributor
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppControlSettingsBackupContributor @Inject constructor(
    settings: AppControlSettings,
) : DataStoreSettingsBackupContributor(settings.dataStore) {
    override val key = "appcontrol"
}

@Module
@InstallIn(SingletonComponent::class)
abstract class AppControlSettingsBackupModule {
    @Binds
    @IntoSet
    abstract fun bind(c: AppControlSettingsBackupContributor): ConfigBackupContributor
}
