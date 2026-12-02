package com.kmtech.spacetidy.common.ads

import android.app.Activity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton

/** FOSS has no ad-consent SDK and never permits ad requests. */
@Singleton
class AdsConsentProviderFoss @Inject constructor() : AdsConsentProvider {
    override val canRequestAds: StateFlow<Boolean> = MutableStateFlow(false)
    override val privacyOptionsRequired: StateFlow<Boolean> = MutableStateFlow(false)

    override suspend fun refresh(activity: Activity): Boolean = false

    override suspend fun showPrivacyOptions(activity: Activity) = Unit
}
