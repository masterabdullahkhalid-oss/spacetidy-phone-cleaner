package com.kmtech.spacetidy.squeezer.ui.settings

import dagger.hilt.android.lifecycle.HiltViewModel
import com.kmtech.spacetidy.common.WebpageTool
import com.kmtech.spacetidy.common.coroutine.DispatcherProvider
import com.kmtech.spacetidy.common.datastore.value
import com.kmtech.spacetidy.common.debug.logging.log
import com.kmtech.spacetidy.common.debug.logging.logTag
import com.kmtech.spacetidy.common.flow.combine
import com.kmtech.spacetidy.common.uix.ViewModel4
import com.kmtech.spacetidy.squeezer.core.CompressibleImage
import com.kmtech.spacetidy.squeezer.core.SqueezerSettings
import com.kmtech.spacetidy.squeezer.core.history.CompressionHistoryDatabase
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject


@HiltViewModel
class SqueezerSettingsViewModel @Inject constructor(
    dispatcherProvider: DispatcherProvider,
    private val settings: SqueezerSettings,
    private val historyDatabase: CompressionHistoryDatabase,
    private val webpageTool: WebpageTool,
) : ViewModel4(dispatcherProvider, tag = TAG) {

    val state: StateFlow<State> = combine(
        settings.includeJpeg.flow,
        settings.includeWebp.flow,
        settings.includeHeic.flow,
        settings.includeVideo.flow,
        settings.includeLossyAuxImages.flow,
        settings.includeMotionPhotos.flow,
        settings.includeOversizedImages.flow,
        settings.skipPreviouslyCompressed.flow,
        settings.writeExifMarker.flow,
        settings.minSizeBytes.flow,
        historyDatabase.count,
        historyDatabase.databaseSize,
    ) { jpeg, webp, heic, video, lossyAux, motion, oversized, skipCompressed, exif, minSize, historyCount, historySize ->
        State(
            includeJpeg = jpeg,
            includeWebp = webp,
            includeHeic = heic,
            isHeicSupported = CompressibleImage.isHeicEncodingSupported(),
            includeVideo = video,
            includeLossyAuxImages = lossyAux,
            includeMotionPhotos = motion,
            includeOversizedImages = oversized,
            skipPreviouslyCompressed = skipCompressed,
            writeExifMarker = exif,
            minSizeBytes = minSize,
            historyCount = historyCount,
            historyDatabaseSize = historySize,
        )
    }.safeStateIn(
        initialValue = State(),
        onError = { State() },
    )

    fun setIncludeJpeg(value: Boolean) = launch {
        settings.includeJpeg.value(value)
    }

    fun setIncludeWebp(value: Boolean) = launch {
        settings.includeWebp.value(value)
    }

    fun setIncludeHeic(value: Boolean) = launch {
        settings.includeHeic.value(value)
    }

    fun setIncludeVideo(value: Boolean) = launch {
        settings.includeVideo.value(value)
    }

    fun setIncludeLossyAuxImages(value: Boolean) = launch {
        settings.includeLossyAuxImages.value(value)
    }

    fun setIncludeMotionPhotos(value: Boolean) = launch {
        settings.includeMotionPhotos.value(value)
    }

    fun setIncludeOversizedImages(value: Boolean) = launch {
        settings.includeOversizedImages.value(value)
    }

    fun setSkipPreviouslyCompressed(value: Boolean) = launch {
        settings.skipPreviouslyCompressed.value(value)
    }

    fun setWriteExifMarker(value: Boolean) = launch {
        settings.writeExifMarker.value(value)
    }

    fun setMinSizeBytes(value: Long) = launch {
        settings.minSizeBytes.value(value)
    }

    fun clearHistory() = launch {
        log(TAG) { "clearHistory()" }
        historyDatabase.clear()
    }

    fun onHelpClick() {
        webpageTool.open(HELP_URL)
    }

    data class State(
        val includeJpeg: Boolean = true,
        val includeWebp: Boolean = true,
        val includeHeic: Boolean = false,
        val isHeicSupported: Boolean = false,
        val includeVideo: Boolean = false,
        val includeLossyAuxImages: Boolean = false,
        val includeMotionPhotos: Boolean = false,
        val includeOversizedImages: Boolean = false,
        val skipPreviouslyCompressed: Boolean = true,
        val writeExifMarker: Boolean = false,
        val minSizeBytes: Long = SqueezerSettings.MIN_FILE_SIZE,
        val historyCount: Int = 0,
        val historyDatabaseSize: Long = 0L,
    )

    companion object {
        private val TAG = logTag("Settings", "Squeezer", "ViewModel")
        private const val HELP_URL = "https://sdmse.darken.eu/mediasqueeze#settings"
    }
}
