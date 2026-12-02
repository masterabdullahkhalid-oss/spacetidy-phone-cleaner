package com.kmtech.spacetidy.common.ads

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier

/** Shared screens use this SDK-free boundary to render an approved ad placement. */
interface AdsUi {
    @Composable
    fun Slot(placement: AdPlacement, modifier: Modifier = Modifier)

    @Composable
    fun RewardedAction(
        placement: AdPlacement,
        onRewardEarned: () -> Unit,
        content: @Composable (canShow: Boolean, isLoading: Boolean, showAd: () -> Unit) -> Unit,
    )
}

object NoAdsUi : AdsUi {
    @Composable
    override fun Slot(placement: AdPlacement, modifier: Modifier) = Unit

    @Composable
    override fun RewardedAction(
        placement: AdPlacement,
        onRewardEarned: () -> Unit,
        content: @Composable (canShow: Boolean, isLoading: Boolean, showAd: () -> Unit) -> Unit,
    ) = content(false, false) {}
}

val LocalAdsUi = staticCompositionLocalOf<AdsUi> { NoAdsUi }

@Composable
fun AdSlot(placement: AdPlacement, modifier: Modifier = Modifier) {
    LocalAdsUi.current.Slot(placement, modifier)
}

@Composable
fun RewardedAdAction(
    placement: AdPlacement,
    onRewardEarned: () -> Unit,
    content: @Composable (canShow: Boolean, isLoading: Boolean, showAd: () -> Unit) -> Unit,
) {
    LocalAdsUi.current.RewardedAction(placement, onRewardEarned, content)
}
