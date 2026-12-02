package com.kmtech.spacetidy.common.ads

import com.kmtech.spacetidy.common.coroutine.AppScope
import com.kmtech.spacetidy.common.upgrade.UpgradeRepo
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

/** Central live gate used by ad UI and request code. Unknown state always denies a request. */
@Singleton
class AdsEligibilityRepository @Inject constructor(
    upgradeRepo: UpgradeRepo,
    consentProvider: AdsConsentProvider,
    @AppScope appScope: CoroutineScope,
) {
    private val impressionsByPlacement = MutableStateFlow<Map<AdPlacement, Int>>(emptyMap())
    private val reservedRequestsByPlacement = MutableStateFlow<Map<AdPlacement, Int>>(emptyMap())

    val state: StateFlow<AdsEligibilityState> = combine(
        upgradeRepo.upgradeInfo,
        consentProvider.canRequestAds,
        impressionsByPlacement,
        reservedRequestsByPlacement,
    ) { upgradeInfo, canRequestAds, impressions, reservations ->
        AdsEligibilityState(
            buildVariant = when (upgradeInfo.type) {
                UpgradeRepo.Type.FOSS -> AdsBuildVariant.FOSS
                UpgradeRepo.Type.GPLAY -> AdsBuildVariant.GPLAY
            },
            proStatus = when {
                !upgradeInfo.isSettled -> AdsProStatus.UNKNOWN
                upgradeInfo.isPro -> AdsProStatus.PRO
                else -> AdsProStatus.FREE
            },
            proStatusSettled = upgradeInfo.isSettled,
            canRequestAds = canRequestAds,
            impressionsByPlacement = impressions,
            reservedRequestsByPlacement = reservations,
        )
    }.stateIn(
        scope = appScope,
        started = SharingStarted.Eagerly,
        initialValue = DENIED_UNTIL_STATE_IS_KNOWN,
    )

    fun canRequestAd(placement: AdPlacement): Flow<Boolean> = state
        .map { AdsEligibilityPolicy.canRequestAd(placement, it) }
        .distinctUntilChanged()

    /** Reserve the placement before starting an SDK request so concurrent UI events cannot exceed its cap. */
    @Synchronized
    fun reserveAdRequest(placement: AdPlacement): Boolean {
        if (!AdsEligibilityPolicy.canRequestAd(placement, state.value)) return false

        val impressions = impressionsByPlacement.value.getOrDefault(placement, 0)
        val reservations = reservedRequestsByPlacement.value.getOrDefault(placement, 0)
        if (impressions + reservations >= placement.maxImpressionsPerProcess) return false

        reservedRequestsByPlacement.update { current ->
            current + (placement to (current.getOrDefault(placement, 0) + 1))
        }
        return true
    }

    /** Release a request reservation after no-fill, cancellation, or load failure. */
    @Synchronized
    fun releaseAdRequest(placement: AdPlacement) {
        reservedRequestsByPlacement.update { current -> decrement(current, placement) }
    }

    /** Call from the SDK's impression callback, never when an ad is merely requested or loaded. */
    @Synchronized
    fun recordImpression(placement: AdPlacement) {
        reservedRequestsByPlacement.update { current -> decrement(current, placement) }
        impressionsByPlacement.update { current ->
            val currentCount = current.getOrDefault(placement, 0)
            if (currentCount >= placement.maxImpressionsPerProcess) {
                current
            } else {
                current + (placement to currentCount + 1)
            }
        }
    }

    private fun decrement(current: Map<AdPlacement, Int>, placement: AdPlacement): Map<AdPlacement, Int> {
        val count = current.getOrDefault(placement, 0)
        return when {
            count <= 1 -> current - placement
            else -> current + (placement to count - 1)
        }
    }

    private companion object {
        val DENIED_UNTIL_STATE_IS_KNOWN = AdsEligibilityState(
            buildVariant = AdsBuildVariant.FOSS,
            proStatus = AdsProStatus.UNKNOWN,
            proStatusSettled = false,
            canRequestAds = false,
        )
    }
}
