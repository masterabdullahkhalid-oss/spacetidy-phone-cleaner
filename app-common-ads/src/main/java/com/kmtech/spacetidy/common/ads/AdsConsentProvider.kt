package com.kmtech.spacetidy.common.ads

import android.app.Activity
import kotlinx.coroutines.flow.StateFlow

/**
 * Supplies the current consent gate to the ads boundary. Implementations must start closed and
 * only emit true after the consent SDK reports that ad requests are allowed.
 */
interface AdsConsentProvider {
    val canRequestAds: StateFlow<Boolean>
    val privacyOptionsRequired: StateFlow<Boolean>

    /** Refresh consent for this app session, showing a required UMP form if one is due. */
    suspend fun refresh(activity: Activity): Boolean

    /** Present UMP privacy options when the SDK says a publisher entry point is required. */
    suspend fun showPrivacyOptions(activity: Activity)
}
