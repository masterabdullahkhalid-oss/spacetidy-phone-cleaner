package com.kmtech.spacetidy.common.ads

import android.app.Activity
import android.content.Context
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume

/**
 * GPlay UMP consent and Mobile Ads SDK lifecycle. Consent UI is only shown when the caller reaches
 * the first eligible ad surface, keeping onboarding and permission setup ad-free.
 */
@Singleton
class AdsConsentProviderGplay @Inject constructor(
    @ApplicationContext context: Context,
) : AdsConsentProvider {
    private val consentInformation = UserMessagingPlatform.getConsentInformation(context.applicationContext)
    private val consentMutex = Mutex()
    private val _canRequestAds = MutableStateFlow(false)
    private val _privacyOptionsRequired = MutableStateFlow(false)
    private var consentRefreshedThisProcess = false

    override val canRequestAds: StateFlow<Boolean> = _canRequestAds
    override val privacyOptionsRequired: StateFlow<Boolean> = _privacyOptionsRequired

    override suspend fun refresh(activity: Activity): Boolean = consentMutex.withLock {
        if (consentRefreshedThisProcess) return@withLock consentInformation.canRequestAds()

        val updated = requestConsentInfoUpdate(activity)
        if (updated) {
            loadAndShowConsentFormIfRequired(activity)
        }

        val allowed = consentInformation.canRequestAds()
        _privacyOptionsRequired.value = consentInformation.privacyOptionsRequirementStatus ==
            ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED
        consentRefreshedThisProcess = true

        _canRequestAds.value = allowed
        allowed
    }

    override suspend fun showPrivacyOptions(activity: Activity) = consentMutex.withLock {
        if (!_privacyOptionsRequired.value) return@withLock

        suspendCancellableCoroutine { continuation ->
            UserMessagingPlatform.showPrivacyOptionsForm(activity) {
                if (continuation.isActive) continuation.resume(Unit)
            }
        }

        val allowed = consentInformation.canRequestAds()
        _canRequestAds.value = allowed
        _privacyOptionsRequired.value = consentInformation.privacyOptionsRequirementStatus ==
            ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED
    }

    private suspend fun requestConsentInfoUpdate(activity: Activity): Boolean =
        suspendCancellableCoroutine { continuation ->
            consentInformation.requestConsentInfoUpdate(
                activity,
                ConsentRequestParameters.Builder().build(),
                { if (continuation.isActive) continuation.resume(true) },
                { if (continuation.isActive) continuation.resume(false) },
            )
        }

    private suspend fun loadAndShowConsentFormIfRequired(activity: Activity) =
        suspendCancellableCoroutine { continuation ->
            UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) {
                if (continuation.isActive) continuation.resume(Unit)
            }
        }
}
