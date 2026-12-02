package com.kmtech.spacetidy.common.previews

import dagger.hilt.android.lifecycle.HiltViewModel
import com.kmtech.spacetidy.common.coroutine.DispatcherProvider
import com.kmtech.spacetidy.common.debug.logging.Logging.Priority.WARN
import com.kmtech.spacetidy.common.debug.logging.asLog
import com.kmtech.spacetidy.common.debug.logging.log
import com.kmtech.spacetidy.common.debug.logging.logTag
import com.kmtech.spacetidy.common.files.APath
import com.kmtech.spacetidy.common.files.APathLookup
import com.kmtech.spacetidy.common.files.GatewaySwitch
import com.kmtech.spacetidy.common.files.lookup
import com.kmtech.spacetidy.common.uix.ViewModel4
import javax.inject.Inject

@HiltViewModel
class PreviewViewModel @Inject constructor(
    dispatcherProvider: DispatcherProvider,
    private val gatewaySwitch: GatewaySwitch,
) : ViewModel4(dispatcherProvider, tag = TAG) {

    suspend fun resolveLookup(path: APath): APathLookup<*>? = try {
        path.lookup(gatewaySwitch)
    } catch (e: Exception) {
        log(TAG, WARN) { "resolveLookup($path) failed: ${e.asLog()}" }
        errorEvents.tryEmit(e)
        null
    }

    companion object {
        private val TAG = logTag("Preview", "ViewModel")
    }
}
