package com.kmtech.spacetidy.main.core

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import com.kmtech.spacetidy.common.datastore.value
import com.kmtech.spacetidy.common.device.RomTypeProvider
import javax.inject.Singleton

@InstallIn(SingletonComponent::class)
@Module
class RomTypeModule {

    @Provides
    @Singleton
    fun provideRomTypeProvider(generalSettings: GeneralSettings): RomTypeProvider = RomTypeProvider {
        generalSettings.romTypeDetection.value()
    }
}
