package com.kmtech.spacetidy.common.ads

/** Ad formats used by the approved SD Maid SE placements. */
enum class AdFormat {
    BANNER,
    NATIVE,
    REWARDED,
}

/**
 * Allowlisted ad surfaces. Sensitive tool, permission, destructive-action, support, and billing
 * screens deliberately have no placement in this list.
 */
enum class AdPlacement(
    val format: AdFormat,
    val maxImpressionsPerProcess: Int = 1,
) {
    DASHBOARD_NATIVE(AdFormat.NATIVE),
    REPORTS_BANNER(AdFormat.BANNER),
    SPACE_HISTORY_BANNER(AdFormat.BANNER),
    SQUEEZER_REWARDED(AdFormat.REWARDED),
}

enum class AdsBuildVariant {
    FOSS,
    GPLAY,
}

enum class AdsProStatus {
    UNKNOWN,
    FREE,
    PRO,
}

/** Snapshot of the checks that must pass before asking the ad SDK for an ad. */
data class AdsEligibilityState(
    val buildVariant: AdsBuildVariant,
    val proStatus: AdsProStatus,
    val proStatusSettled: Boolean,
    val canRequestAds: Boolean,
    val impressionsByPlacement: Map<AdPlacement, Int> = emptyMap(),
    val reservedRequestsByPlacement: Map<AdPlacement, Int> = emptyMap(),
)

object AdsEligibilityPolicy {
    /**
     * Fail closed until the build, Pro entitlement, and UMP consent state are all known.
     * FOSS and Pro users never request ads. The [AdPlacement] type itself is the allowlist.
     */
    fun canRequestAd(
        placement: AdPlacement,
        state: AdsEligibilityState,
    ): Boolean = canReachConsentPrompt(placement, state) && state.canRequestAds

    /** Lets an explicit rewarded CTA run UMP before reserving the ad request. */
    fun canReachConsentPrompt(
        placement: AdPlacement,
        state: AdsEligibilityState,
    ): Boolean = state.buildVariant == AdsBuildVariant.GPLAY &&
        state.proStatus == AdsProStatus.FREE &&
        state.proStatusSettled &&
        state.impressionsByPlacement.getOrDefault(placement, 0) +
        state.reservedRequestsByPlacement.getOrDefault(placement, 0) <
        placement.maxImpressionsPerProcess &&
        placement.isEnabled()

    private fun AdPlacement.isEnabled(): Boolean = when (this) {
        AdPlacement.DASHBOARD_NATIVE,
        AdPlacement.REPORTS_BANNER,
        AdPlacement.SPACE_HISTORY_BANNER,
        AdPlacement.SQUEEZER_REWARDED,
        -> true
    }
}
