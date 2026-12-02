package com.kmtech.spacetidy.common.ads

import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test
import testhelpers.BaseTest

class RewardedAdCallbackGateTest : BaseTest() {

    @Test
    fun `repeated impression callbacks record only one impression and never grant a reward`() {
        var impressions = 0
        var rewards = 0
        val gate = RewardedAdCallbackGate(
            onImpression = { impressions++ },
            onRewardEarned = { rewards++ },
        )

        gate.recordImpressionIfNeeded()
        gate.recordImpressionIfNeeded()

        impressions shouldBe 1
        rewards shouldBe 0
    }

    @Test
    fun `earned callback records an impression first and grants one reward once`() {
        val events = mutableListOf<String>()
        val gate = RewardedAdCallbackGate(
            onImpression = { events += "impression" },
            onRewardEarned = { events += "reward" },
        )

        gate.deliverRewardIfNeeded()
        gate.deliverRewardIfNeeded()

        events shouldContainExactly listOf("impression", "reward")
    }

    @Test
    fun `earned callback after impression does not count the impression twice`() {
        val events = mutableListOf<String>()
        val gate = RewardedAdCallbackGate(
            onImpression = { events += "impression" },
            onRewardEarned = { events += "reward" },
        )

        gate.recordImpressionIfNeeded()
        gate.deliverRewardIfNeeded()

        events shouldContainExactly listOf("impression", "reward")
    }
}
