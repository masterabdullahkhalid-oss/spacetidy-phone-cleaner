package com.kmtech.spacetidy.common.ads

import java.util.concurrent.atomic.AtomicBoolean

/** Keeps rewarded SDK callbacks from recording duplicate impressions or granting duplicate rewards. */
class RewardedAdCallbackGate(
    private val onImpression: () -> Unit,
    private val onRewardEarned: () -> Unit,
) {
    private val impressionRecorded = AtomicBoolean(false)
    private val rewardDelivered = AtomicBoolean(false)

    fun recordImpressionIfNeeded() {
        if (impressionRecorded.compareAndSet(false, true)) onImpression()
    }

    fun deliverRewardIfNeeded() {
        if (rewardDelivered.compareAndSet(false, true)) {
            recordImpressionIfNeeded()
            onRewardEarned()
        }
    }
}
