package com.kmtech.spacetidy.common.ads

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@InstallIn(SingletonComponent::class)
@Module
abstract class AdsModule {
    @Binds
    @Singleton
    abstract fun consentProvider(provider: AdsConsentProviderFoss): AdsConsentProvider

    @Binds
    @Singleton
    abstract fun adsUi(provider: NoAdsUiImpl): AdsUi
}
