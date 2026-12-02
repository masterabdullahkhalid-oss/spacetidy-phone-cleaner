package com.kmtech.spacetidy.main.ui.settings

import android.app.Activity
import android.os.Build
import androidx.lifecycle.SavedStateHandle
import dagger.hilt.android.lifecycle.HiltViewModel
import com.kmtech.spacetidy.common.BuildConfigWrap
import com.kmtech.spacetidy.common.ClipboardHelper
import com.kmtech.spacetidy.common.SdmSeLinks
import com.kmtech.spacetidy.common.ads.AdsConsentProvider
import com.kmtech.spacetidy.common.WebpageTool
import com.kmtech.spacetidy.common.coroutine.DispatcherProvider
import com.kmtech.spacetidy.common.debug.logging.logTag
import com.kmtech.spacetidy.common.flow.SingleEventFlow
import com.kmtech.spacetidy.common.uix.ViewModel4
import com.kmtech.spacetidy.main.core.CurriculumVitae
import com.kmtech.spacetidy.setup.SetupManager
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    @Suppress("unused") val handle: SavedStateHandle,
    dispatcherProvider: DispatcherProvider,
    private val setupManager: SetupManager,
    private val webpageTool: WebpageTool,
    private val clipboardHelper: ClipboardHelper,
    private val curriculumVitae: CurriculumVitae,
    private val adsConsentProvider: AdsConsentProvider,
) : ViewModel4(dispatcherProvider, TAG) {

    val events = SingleEventFlow<SettingEvents>()

    val state: StateFlow<State> = combine(
        setupManager.state,
        adsConsentProvider.privacyOptionsRequired,
    ) { setupState, privacyOptionsRequired ->
        State(
            setupDone = setupState.isDone,
            privacyOptionsRequired = privacyOptionsRequired,
        )
    }
        .safeStateIn(
            initialValue = State(),
            onError = { State() },
        )

    fun openWebsite(url: String) {
        webpageTool.open(url)
    }

    fun openPrivacyPolicy() {
        webpageTool.open(SdmSeLinks.PRIVACY_POLICY)
    }

    fun showPrivacyOptions(activity: Activity) = launch {
        adsConsentProvider.showPrivacyOptions(activity)
    }

    private suspend fun getVersionText() = """
            Build: `${BuildConfigWrap.VERSION_DESCRIPTION}`
            Update history: `${curriculumVitae.history.first()}`
            ROM: `${Build.FINGERPRINT}`
        """.trimIndent()

    fun showVersionInfos() = launch {
        events.emit(SettingEvents.ShowVersionInfo(getVersionText()))
    }

    fun copyVersionInfos() = launch {
        clipboardHelper.copyToClipboard(getVersionText())
    }

    data class State(
        // Nullable = "not yet known"; avoids a one-frame flash of the setup tint for set-up users
        // before the first upstream emission under WhileSubscribed.
        val setupDone: Boolean? = null,
        val privacyOptionsRequired: Boolean = false,
    )

    companion object {
        private val TAG = logTag("Settings", "ViewModel")
    }
}
