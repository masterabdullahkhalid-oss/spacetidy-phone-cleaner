package com.kmtech.spacetidy.common.ads

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NoAdsUiImpl @Inject constructor() : AdsUi {
    @Composable
    override fun Slot(placement: AdPlacement, modifier: Modifier) = Unit

    @Composable
    override fun RewardedAction(
        placement: AdPlacement,
        onRewardEarned: () -> Unit,
        content: @Composable (canShow: Boolean, isLoading: Boolean, showAd: () -> Unit) -> Unit,
    ) = content(false, false) {}
}
