package com.kmtech.spacetidy.scheduler.ui.settings

import dagger.hilt.android.lifecycle.HiltViewModel
import com.kmtech.spacetidy.common.WebpageTool
import com.kmtech.spacetidy.common.coroutine.DispatcherProvider
import com.kmtech.spacetidy.common.datastore.value
import com.kmtech.spacetidy.common.debug.logging.logTag
import com.kmtech.spacetidy.common.flow.combine
import com.kmtech.spacetidy.common.uix.ViewModel4
import com.kmtech.spacetidy.scheduler.core.SchedulerSettings
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
class SchedulerSettingsViewModel @Inject constructor(
    dispatcherProvider: DispatcherProvider,
    private val settings: SchedulerSettings,
    private val webpageTool: WebpageTool,
) : ViewModel4(dispatcherProvider = dispatcherProvider, tag = TAG) {

    val state: StateFlow<State> = combine(
        settings.skipWhenPowerSaving.flow,
        settings.skipWhenNotCharging.flow,
        settings.useAutomation.flow,
    ) { skipPowerSave, skipNotCharging, useAuto ->
        State(
            skipWhenPowerSaving = skipPowerSave,
            skipWhenNotCharging = skipNotCharging,
            useAutomation = useAuto,
        )
    }.safeStateIn(
        initialValue = State(),
        onError = { State() },
    )

    fun setSkipWhenPowerSaving(value: Boolean) = launch {
        settings.skipWhenPowerSaving.value(value)
    }

    fun setSkipWhenNotCharging(value: Boolean) = launch {
        settings.skipWhenNotCharging.value(value)
    }

    fun setUseAutomation(value: Boolean) = launch {
        settings.useAutomation.value(value)
    }

    fun onHelpClick() {
        webpageTool.open(HELP_URL)
    }

    data class State(
        val skipWhenPowerSaving: Boolean = true,
        val skipWhenNotCharging: Boolean = false,
        val useAutomation: Boolean = false,
    )

    companion object {
        private val TAG = logTag("Scheduler", "Settings", "ViewModel")
        private const val HELP_URL = "https://sdmse.darken.eu/scheduler#additional-options"
    }
}
