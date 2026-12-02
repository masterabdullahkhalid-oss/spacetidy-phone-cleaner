package com.kmtech.spacetidy.common.ads

import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test
import testhelpers.BaseTest
import java.io.File

class AdsEligibilityPolicyTest : BaseTest() {

    @Test
    fun `only reviewed dashboard stats and squeezer surfaces are in the placement allowlist`() {
        AdPlacement.entries.toSet() shouldBe setOf(
            AdPlacement.DASHBOARD_NATIVE,
            AdPlacement.REPORTS_BANNER,
            AdPlacement.SPACE_HISTORY_BANNER,
            AdPlacement.SQUEEZER_REWARDED,
        )
    }

    @Test
    fun `production ad slot call sites remain on their approved screens`() {
        val repositoryRoot = File(requireNotNull(System.getProperty("ads.repositoryRoot")))
        val sourcePattern = Regex("\\b(?:AdSlot|RewardedAdAction)\\s*\\(")
        val moduleRoots = repositoryRoot.listFiles().orEmpty().filter { module ->
            module.isDirectory && (
                module.name == "app" ||
                    module.name.startsWith("app-common-") ||
                    module.name.startsWith("app-tool-")
                )
        }

        val actualCallSites = moduleRoots
            .flatMap { module -> module.walkTopDown().filter { file ->
                file.isFile &&
                    file.extension == "kt" &&
                    file.invariantSeparatorsPath.contains("/src/main/") &&
                    sourcePattern.containsMatchIn(file.readText())
            }.toList() }
            .map { repositoryRoot.toPath().relativize(it.toPath()).toString().replace('\\', '/') }
            .toSet()

        actualCallSites shouldBe setOf(
            "app-common-ads/src/main/java/com/kmtech/spacetidy/common/ads/AdsUi.kt",
            "app-common-stats/src/main/java/com/kmtech/spacetidy/stats/ui/reports/reports/ReportsScreen.kt",
            "app-common-stats/src/main/java/com/kmtech/spacetidy/stats/ui/spacehistory/SpaceHistoryScreen.kt",
            "app/src/main/java/com/kmtech/spacetidy/main/ui/dashboard/DashboardScreen.kt",
            "app-tool-squeezer/src/main/java/com/kmtech/spacetidy/squeezer/ui/list/SqueezerListScreen.kt",
        )
    }

    @Test
    fun `FOSS never requests ads or exposes an eligible rewarded prompt`() {
        AdPlacement.entries.forEach { placement ->
            AdsEligibilityPolicy.canRequestAd(placement, eligibleState.copy(buildVariant = AdsBuildVariant.FOSS)) shouldBe false
            AdsEligibilityPolicy.canReachConsentPrompt(placement, eligibleState.copy(buildVariant = AdsBuildVariant.FOSS)) shouldBe false
        }
    }

    @Test
    fun `Pro and unsettled entitlement fail closed`() {
        AdPlacement.entries.forEach { placement ->
            AdsEligibilityPolicy.canRequestAd(placement, eligibleState.copy(proStatus = AdsProStatus.PRO)) shouldBe false
            AdsEligibilityPolicy.canReachConsentPrompt(placement, eligibleState.copy(proStatus = AdsProStatus.PRO)) shouldBe false

            val unknown = eligibleState.copy(proStatus = AdsProStatus.UNKNOWN, proStatusSettled = false)
            AdsEligibilityPolicy.canRequestAd(placement, unknown) shouldBe false
            AdsEligibilityPolicy.canReachConsentPrompt(placement, unknown) shouldBe false
        }
    }

    @Test
    fun `consent denial permits only reaching the explicit consent prompt`() {
        val withoutConsent = eligibleState.copy(canRequestAds = false)

        AdPlacement.entries.forEach { placement ->
            AdsEligibilityPolicy.canReachConsentPrompt(placement, withoutConsent) shouldBe true
            AdsEligibilityPolicy.canRequestAd(placement, withoutConsent) shouldBe false
        }
    }

    @Test
    fun `each approved placement can request only while consent is granted and its cap is available`() {
        AdPlacement.entries.forEach { placement ->
            AdsEligibilityPolicy.canRequestAd(placement, eligibleState) shouldBe true

            val impressionCapReached = eligibleState.copy(
                impressionsByPlacement = mapOf(placement to placement.maxImpressionsPerProcess),
            )
            AdsEligibilityPolicy.canRequestAd(placement, impressionCapReached) shouldBe false

            val requestCapReserved = eligibleState.copy(
                reservedRequestsByPlacement = mapOf(placement to placement.maxImpressionsPerProcess),
            )
            AdsEligibilityPolicy.canRequestAd(placement, requestCapReserved) shouldBe false
        }
    }

    private companion object {
        val eligibleState = AdsEligibilityState(
            buildVariant = AdsBuildVariant.GPLAY,
            proStatus = AdsProStatus.FREE,
            proStatusSettled = true,
            canRequestAds = true,
        )
    }
}
