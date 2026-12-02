package com.kmtech.spacetidy.main.ui.onboarding.versus

import androidx.lifecycle.SavedStateHandle
import dagger.hilt.android.lifecycle.HiltViewModel
import com.kmtech.spacetidy.common.coroutine.DispatcherProvider
import com.kmtech.spacetidy.common.debug.logging.logTag
import com.kmtech.spacetidy.common.uix.ViewModel4
import com.kmtech.spacetidy.main.ui.navigation.OnboardingPrivacyRoute
import javax.inject.Inject

@HiltViewModel
class VersusSetupViewModel @Inject constructor(
    @Suppress("unused") private val handle: SavedStateHandle,
    dispatcherProvider: DispatcherProvider,
) : ViewModel4(dispatcherProvider = dispatcherProvider, tag = TAG) {

    fun onContinue() {
        navTo(OnboardingPrivacyRoute)
    }

    companion object {
        private val TAG = logTag("Onboarding", "Versus", "ViewModel")
    }
}
