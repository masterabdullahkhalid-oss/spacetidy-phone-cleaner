package com.kmtech.spacetidy.main.ui.onboarding.privacy

import androidx.lifecycle.SavedStateHandle
import dagger.hilt.android.lifecycle.HiltViewModel
import com.kmtech.spacetidy.common.SdmSeLinks
import com.kmtech.spacetidy.common.WebpageTool
import com.kmtech.spacetidy.common.coroutine.DispatcherProvider
import com.kmtech.spacetidy.common.datastore.value
import com.kmtech.spacetidy.common.debug.logging.log
import com.kmtech.spacetidy.common.debug.logging.logTag
import com.kmtech.spacetidy.common.uix.ViewModel4
import com.kmtech.spacetidy.common.updater.UpdateChecker
import com.kmtech.spacetidy.main.core.GeneralSettings
import com.kmtech.spacetidy.main.core.motd.MotdSettings
import com.kmtech.spacetidy.main.ui.navigation.OnboardingSetupRoute
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

@HiltViewModel
class OnboardingPrivacyViewModel @Inject constructor(
    @Suppress("unused") private val handle: SavedStateHandle,
    dispatcherProvider: DispatcherProvider,
    private val generalSettings: GeneralSettings,
    private val motdSettings: MotdSettings,
    private val webpageTool: WebpageTool,
    private val updateChecker: UpdateChecker,
) : ViewModel4(dispatcherProvider = dispatcherProvider, tag = TAG) {

    val state: StateFlow<State> = combine(
        motdSettings.isMotdEnabled.flow,
        generalSettings.isUpdateCheckEnabled.flow,
        flow { emit(updateChecker.isCheckSupported()) },
    ) { isMotdEnabled, isUpdateCheckEnabled, isUpdateCheckSupported ->
        State(
            isMotdEnabled = isMotdEnabled,
            isUpdateCheckEnabled = isUpdateCheckEnabled,
            isUpdateCheckSupported = isUpdateCheckSupported,
        )
    }.safeStateIn(
        initialValue = State(),
        onError = { State() },
    )

    fun onContinue() {
        navTo(OnboardingSetupRoute)
    }

    fun goPrivacyPolicy() {
        log(TAG) { "goPrivacyPolicy()" }
        webpageTool.open(SdmSeLinks.PRIVACY_POLICY)
    }

    fun toggleMotd() {
        log(TAG) { "toggleMotd()" }
        // Use the suspend value() on vmScope instead of valueBlocking (runBlocking on the main thread).
        launch { motdSettings.isMotdEnabled.value(!motdSettings.isMotdEnabled.value()) }
    }

    fun toggleUpdateCheck() {
        log(TAG) { "toggleUpdateCheck()" }
        launch { generalSettings.isUpdateCheckEnabled.value(!generalSettings.isUpdateCheckEnabled.value()) }
    }

    data class State(
        val isMotdEnabled: Boolean = true,
        val isUpdateCheckEnabled: Boolean = true,
        val isUpdateCheckSupported: Boolean = false,
    )

    companion object {
        private val TAG = logTag("Onboarding", "Privacy", "ViewModel")
    }
}
