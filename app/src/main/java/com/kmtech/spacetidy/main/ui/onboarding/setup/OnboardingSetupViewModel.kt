package com.kmtech.spacetidy.main.ui.onboarding.setup

import androidx.lifecycle.SavedStateHandle
import dagger.hilt.android.lifecycle.HiltViewModel
import com.kmtech.spacetidy.common.coroutine.DispatcherProvider
import com.kmtech.spacetidy.common.datastore.valueBlocking
import com.kmtech.spacetidy.common.debug.logging.log
import com.kmtech.spacetidy.common.debug.logging.logTag
import com.kmtech.spacetidy.common.navigation.NavigationController
import com.kmtech.spacetidy.common.navigation.routes.DashboardRoute
import com.kmtech.spacetidy.common.uix.ViewModel4
import com.kmtech.spacetidy.main.core.GeneralSettings
import com.kmtech.spacetidy.main.ui.navigation.OnboardingWelcomeRoute
import com.kmtech.spacetidy.setup.SetupRoute
import com.kmtech.spacetidy.setup.SetupScreenOptions
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

@HiltViewModel
class OnboardingSetupViewModel @Inject constructor(
    @Suppress("unused") private val handle: SavedStateHandle,
    dispatcherProvider: DispatcherProvider,
    private val generalSettings: GeneralSettings,
    private val navController: NavigationController,
) : ViewModel4(dispatcherProvider = dispatcherProvider, tag = TAG) {

    // Authoritative, synchronous source of truth for the onboarding choice. Seeded from the persisted
    // value (default true on first run) and persisted blocking in finishOnboarding() BEFORE navigation —
    // SetupScreen starts its tour as soon as it renders, so an async write could race and let the tour
    // start with a stale value.
    private val guidedToursEnabled = MutableStateFlow(generalSettings.isGuidedToursEnabled.valueBlocking)

    val state: StateFlow<State> = guidedToursEnabled
        .map { State(isGuidedToursEnabled = it) }
        .safeStateIn(
            initialValue = State(),
            onError = { State() },
        )

    fun onGuidedToursChanged(enabled: Boolean) {
        log(TAG) { "onGuidedToursChanged($enabled)" }
        // Local state only — persisted once (blocking) in finishOnboarding(). Persisting on every
        // toggle would race the blocking finish write and could land a stale value.
        guidedToursEnabled.value = enabled
    }

    fun finishOnboarding() {
        log(TAG) { "finishOnboarding()" }
        generalSettings.isOnboardingCompleted.valueBlocking = true
        // Persist the tour choice blocking so it's durable before SetupScreen can start its tour.
        generalSettings.isGuidedToursEnabled.valueBlocking = guidedToursEnabled.value
        // Clear onboarding back stack, restore Dashboard as root, then push Setup
        navController.goTo(DashboardRoute, popUpTo = OnboardingWelcomeRoute, inclusive = true)
        navController.goTo(SetupRoute(options = SetupScreenOptions(isOnboarding = true)))
    }

    data class State(
        val isGuidedToursEnabled: Boolean = true,
    )

    companion object {
        private val TAG = logTag("Onboarding", "Setup", "ViewModel")
    }
}
