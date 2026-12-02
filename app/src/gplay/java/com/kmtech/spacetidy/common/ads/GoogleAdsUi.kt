package com.kmtech.spacetidy.common.ads

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.util.TypedValue
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdLoader
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdView
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.kmtech.spacetidy.BuildConfig
import com.kmtech.spacetidy.R
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import javax.inject.Singleton
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.coroutines.resume

@Singleton
class GoogleAdsUi @Inject constructor(
    private val eligibilityRepository: AdsEligibilityRepository,
    private val consentProvider: AdsConsentProvider,
    private val sdkInitializer: GoogleAdsSdkInitializer,
) : AdsUi {
    @Composable
    override fun Slot(placement: AdPlacement, modifier: Modifier) {
        val context = LocalContext.current
        val activity = remember(context) { context.findActivity() }
        val state by eligibilityRepository.state.collectAsStateWithLifecycle()
        val canRequest by eligibilityRepository.canRequestAd(placement)
            .collectAsStateWithLifecycle(initialValue = false)
        val canShowAds = state.buildVariant == AdsBuildVariant.GPLAY &&
            state.proStatus == AdsProStatus.FREE &&
            state.proStatusSettled &&
            consentProvider.canRequestAds.value

        // Consent is refreshed lazily on an allowlisted screen after the Pro state is known. This
        // keeps first-run onboarding, permissions, and Pro users away from ad consent UI.
        LaunchedEffect(activity, state.buildVariant, state.proStatus, state.proStatusSettled) {
            if (
                activity != null &&
                state.buildVariant == AdsBuildVariant.GPLAY &&
                state.proStatus == AdsProStatus.FREE &&
                state.proStatusSettled
            ) {
                consentProvider.refresh(activity)
            }
        }

        if (!canShowAds || activity == null) return

        when (placement) {
            AdPlacement.DASHBOARD_NATIVE -> NativeAdSlot(
                activity = activity,
                placement = placement,
                canRequest = canRequest,
                modifier = modifier,
            )

            AdPlacement.REPORTS_BANNER,
            AdPlacement.SPACE_HISTORY_BANNER,
            -> BannerAdSlot(
                activity = activity,
                placement = placement,
                canRequest = canRequest,
                modifier = modifier,
            )

            AdPlacement.SQUEEZER_REWARDED -> Unit
        }
    }

    @Composable
    override fun RewardedAction(
        placement: AdPlacement,
        onRewardEarned: () -> Unit,
        content: @Composable (canShow: Boolean, isLoading: Boolean, showAd: () -> Unit) -> Unit,
    ) {
        val context = LocalContext.current
        val activity = remember(context) { context.findActivity() }
        val eligibility by eligibilityRepository.state.collectAsStateWithLifecycle()
        val canRequestAds by consentProvider.canRequestAds.collectAsStateWithLifecycle()
        val latestRewardCallback by rememberUpdatedState(onRewardEarned)
        val scope = rememberCoroutineScope()
        var isLoading by remember(placement) { mutableStateOf(false) }
        var consentUnavailable by remember(placement) { mutableStateOf(false) }

        LaunchedEffect(canRequestAds) {
            if (canRequestAds) consentUnavailable = false
        }

        if (activity == null) {
            content(false, isLoading) {}
            return
        }

        val canShow = !consentUnavailable &&
            AdsEligibilityPolicy.canReachConsentPrompt(placement, eligibility)

        val showAd = {
            if (canShow && !isLoading) {
                isLoading = true
                scope.launch {
                    val reservationHeld = AtomicBoolean(false)
                    try {
                        // Consent UI only appears after the user explicitly asks to watch the ad.
                        if (!consentProvider.refresh(activity)) {
                            consentUnavailable = true
                            return@launch
                        }
                        if (!eligibilityRepository.reserveAdRequest(placement)) return@launch
                        reservationHeld.set(true)

                        sdkInitializer.initialize(activity)
                        val ad = loadRewardedAd(activity) ?: return@launch
                        val callbackGate = RewardedAdCallbackGate(
                            onImpression = {
                                if (reservationHeld.compareAndSet(true, false)) {
                                    eligibilityRepository.recordImpression(placement)
                                }
                            },
                            onRewardEarned = { latestRewardCallback() },
                        )

                        suspendCancellableCoroutine { continuation ->
                            ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                                override fun onAdImpression() {
                                    callbackGate.recordImpressionIfNeeded()
                                }

                                override fun onAdDismissedFullScreenContent() {
                                    if (continuation.isActive) continuation.resume(Unit)
                                }

                                override fun onAdFailedToShowFullScreenContent(error: AdError) {
                                    if (continuation.isActive) continuation.resume(Unit)
                                }
                            }

                            try {
                                ad.show(activity) { callbackGate.deliverRewardIfNeeded() }
                            } catch (_: Exception) {
                                if (continuation.isActive) continuation.resume(Unit)
                            }
                        }
                    } catch (_: Exception) {
                        // Failed initialization/load/show leaves the Squeezer action unchanged.
                    } finally {
                        if (reservationHeld.compareAndSet(true, false)) {
                            eligibilityRepository.releaseAdRequest(placement)
                        }
                        isLoading = false
                    }
                }
            }
        }

        content(canShow, isLoading, showAd)
    }

    private suspend fun loadRewardedAd(activity: Activity): RewardedAd? =
        suspendCancellableCoroutine { continuation ->
            RewardedAd.load(
                activity,
                BuildConfig.ADMOB_REWARDED_UNIT_ID,
                AdRequest.Builder().build(),
                object : RewardedAdLoadCallback() {
                    override fun onAdLoaded(ad: RewardedAd) {
                        if (continuation.isActive) continuation.resume(ad)
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        if (continuation.isActive) continuation.resume(null)
                    }
                },
            )
        }

    @Composable
    private fun NativeAdSlot(
        activity: Activity,
        placement: AdPlacement,
        canRequest: Boolean,
        modifier: Modifier,
    ) {
        val adState = remember { mutableStateOf<NativeAd?>(null) }
        val reservationHeld = remember { mutableStateOf(false) }
        var requestFinished by remember { mutableStateOf(false) }

        DisposableEffect(Unit) {
            onDispose {
                if (reservationHeld.value) eligibilityRepository.releaseAdRequest(placement)
                adState.value?.destroy()
            }
        }

        LaunchedEffect(canRequest) {
            if (!canRequest || requestFinished || adState.value != null) return@LaunchedEffect
            if (!eligibilityRepository.reserveAdRequest(placement)) return@LaunchedEffect
            reservationHeld.value = true

            try {
                sdkInitializer.initialize(activity)
            } catch (_: Exception) {
                eligibilityRepository.releaseAdRequest(placement)
                reservationHeld.value = false
                requestFinished = true
                return@LaunchedEffect
            }

            val loader = AdLoader.Builder(activity, BuildConfig.ADMOB_NATIVE_UNIT_ID)
                .forNativeAd { nativeAd -> adState.value = nativeAd }
                .withAdListener(object : AdListener() {
                    override fun onAdImpression() {
                        if (reservationHeld.value) {
                            eligibilityRepository.recordImpression(placement)
                            reservationHeld.value = false
                        }
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        if (reservationHeld.value) {
                            eligibilityRepository.releaseAdRequest(placement)
                            reservationHeld.value = false
                        }
                        requestFinished = true
                    }
                })
                .build()
            loader.loadAd(AdRequest.Builder().build())
        }

        adState.value?.let { nativeAd ->
            AndroidView(
                factory = { createNativeAdView(activity, nativeAd) },
                modifier = modifier.fillMaxWidth().wrapContentHeight(),
            )
        }
    }

    @Composable
    private fun BannerAdSlot(
        activity: Activity,
        placement: AdPlacement,
        canRequest: Boolean,
        modifier: Modifier,
    ) {
        val lifecycleOwner = LocalLifecycleOwner.current
        val adState = remember { mutableStateOf<AdView?>(null) }
        val reservationHeld = remember { mutableStateOf(false) }
        var loaded by remember { mutableStateOf(false) }
        var requestFinished by remember { mutableStateOf(false) }
        DisposableEffect(lifecycleOwner, adState) {
            val observer = LifecycleEventObserver { _, event ->
                when (event) {
                    Lifecycle.Event.ON_RESUME -> adState.value?.resume()
                    Lifecycle.Event.ON_PAUSE -> adState.value?.pause()
                    else -> Unit
                }
            }
            lifecycleOwner.lifecycle.addObserver(observer)
            onDispose {
                lifecycleOwner.lifecycle.removeObserver(observer)
                if (reservationHeld.value) eligibilityRepository.releaseAdRequest(placement)
                adState.value?.destroy()
            }
        }

        BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
            val widthDp = maxWidth.value.toInt()
            LaunchedEffect(canRequest, widthDp) {
                if (!canRequest || widthDp <= 0 || requestFinished || adState.value != null) return@LaunchedEffect
                if (!eligibilityRepository.reserveAdRequest(placement)) return@LaunchedEffect
                reservationHeld.value = true

                try {
                    sdkInitializer.initialize(activity)
                } catch (_: Exception) {
                    eligibilityRepository.releaseAdRequest(placement)
                    reservationHeld.value = false
                    requestFinished = true
                    return@LaunchedEffect
                }

                val adView = AdView(activity).apply {
                    adUnitId = BuildConfig.ADMOB_BANNER_UNIT_ID
                    setAdSize(AdSize.getLargeAnchoredAdaptiveBannerAdSize(activity, widthDp))
                    adListener = object : AdListener() {
                        override fun onAdLoaded() {
                            loaded = true
                            if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
                                resume()
                            }
                        }

                        override fun onAdImpression() {
                            if (reservationHeld.value) {
                                eligibilityRepository.recordImpression(placement)
                                reservationHeld.value = false
                            }
                        }

                        override fun onAdFailedToLoad(error: LoadAdError) {
                            if (reservationHeld.value) {
                                eligibilityRepository.releaseAdRequest(placement)
                                reservationHeld.value = false
                            }
                            requestFinished = true
                        }
                    }
                }
                adState.value = adView
                adView.loadAd(AdRequest.Builder().build())
            }

            if (loaded) {
                adState.value?.let { adView ->
                    AndroidView(
                        factory = { adView },
                        modifier = Modifier.fillMaxWidth().wrapContentHeight(),
                    )
                }
            }
        }
    }
}

@Singleton
class GoogleAdsSdkInitializer @Inject constructor() {
    private val lock = Any()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var initialization: CompletableDeferred<Unit>? = null

    suspend fun initialize(context: Context) {
        val pending = synchronized(lock) {
            initialization ?: CompletableDeferred<Unit>().also { deferred ->
                initialization = deferred
                scope.launch {
                    runCatching {
                        com.google.android.gms.ads.MobileAds.initialize(context.applicationContext) {
                            deferred.complete(Unit)
                        }
                    }.onFailure { error ->
                        synchronized(lock) {
                            if (initialization === deferred) initialization = null
                        }
                        deferred.completeExceptionally(error)
                    }
                }
            }
        }
        pending.await()
    }
}

private fun createNativeAdView(context: Context, ad: NativeAd): NativeAdView {
    fun dp(value: Int) = (value * context.resources.displayMetrics.density).toInt()
    fun themedColor(attribute: Int, fallback: Int): Int = TypedValue().let { value ->
        if (context.theme.resolveAttribute(attribute, value, true)) value.data else fallback
    }

    val adView = NativeAdView(context)
    val card = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(16), dp(12), dp(16), dp(16))
        background = GradientDrawable().apply {
            setColor(themedColor(android.R.attr.colorBackground, Color.WHITE))
            cornerRadius = dp(16).toFloat()
            setStroke(dp(1), themedColor(android.R.attr.textColorSecondary, Color.LTGRAY))
        }
    }
    val label = TextView(context).apply {
        text = context.getString(R.string.ads_ad_label)
        textSize = 12f
        setTextColor(themedColor(android.R.attr.textColorSecondary, Color.DKGRAY))
    }
    val contentRow = LinearLayout(context).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = android.view.Gravity.CENTER_VERTICAL
    }
    val icon = ImageView(context).apply {
        scaleType = ImageView.ScaleType.CENTER_CROP
        layoutParams = LinearLayout.LayoutParams(dp(48), dp(48)).apply { marginEnd = dp(12) }
    }
    val textColumn = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }
    val headline = TextView(context).apply {
        textSize = 16f
        setTextColor(themedColor(android.R.attr.textColorPrimary, Color.BLACK))
        maxLines = 2
    }
    val body = TextView(context).apply {
        textSize = 14f
        setTextColor(themedColor(android.R.attr.textColorSecondary, Color.DKGRAY))
        maxLines = 3
    }
    val callToAction = Button(context).apply {
        isAllCaps = false
        textSize = 14f
    }

    textColumn.addView(headline, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
    textColumn.addView(body, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = dp(4) })
    contentRow.addView(icon)
    contentRow.addView(textColumn, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
    card.addView(label, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT))
    card.addView(contentRow, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = dp(8) })
    card.addView(callToAction, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = dp(8) })
    adView.addView(card, ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

    headline.text = ad.headline
    ad.body?.let { body.text = it } ?: run { body.visibility = android.view.View.GONE }
    ad.callToAction?.let { callToAction.text = it } ?: run { callToAction.visibility = android.view.View.GONE }
    ad.icon?.drawable?.let { icon.setImageDrawable(it) } ?: run { icon.visibility = android.view.View.GONE }

    adView.headlineView = headline
    adView.bodyView = body
    adView.callToActionView = callToAction
    adView.iconView = icon
    adView.setNativeAd(ad)
    return adView
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@InstallIn(SingletonComponent::class)
@Module
abstract class GoogleAdsUiModule {
    @Binds
    @Singleton
    abstract fun adsUi(implementation: GoogleAdsUi): AdsUi
}
