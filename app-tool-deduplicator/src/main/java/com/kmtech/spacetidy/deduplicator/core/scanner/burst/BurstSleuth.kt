package com.kmtech.spacetidy.deduplicator.core.scanner.burst

import androidx.exifinterface.media.ExifInterface
import com.kmtech.spacetidy.common.ca.toCaString
import com.kmtech.spacetidy.common.coroutine.DispatcherProvider
import com.kmtech.spacetidy.common.debug.logging.Logging.Priority.INFO
import com.kmtech.spacetidy.common.debug.logging.Logging.Priority.VERBOSE
import com.kmtech.spacetidy.common.debug.logging.Logging.Priority.WARN
import com.kmtech.spacetidy.common.debug.logging.log
import com.kmtech.spacetidy.common.debug.logging.logTag
import com.kmtech.spacetidy.common.files.APathLookup
import com.kmtech.spacetidy.common.files.GatewaySwitch
import com.kmtech.spacetidy.common.files.extension
import com.kmtech.spacetidy.common.files.inputStream
import com.kmtech.spacetidy.common.flow.throttleLatest
import com.kmtech.spacetidy.common.progress.Progress
import com.kmtech.spacetidy.common.progress.increaseProgress
import com.kmtech.spacetidy.common.progress.updateProgressCount
import com.kmtech.spacetidy.common.progress.updateProgressPrimary
import com.kmtech.spacetidy.common.progress.updateProgressSecondary
import com.kmtech.spacetidy.deduplicator.R
import com.kmtech.spacetidy.deduplicator.core.Duplicate
import com.kmtech.spacetidy.deduplicator.core.scanner.CommonFilesCheck
import com.kmtech.spacetidy.deduplicator.core.scanner.Sleuth
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flatMapMerge
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.toList
import java.io.IOException
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.UUID
import javax.inject.Inject

class BurstSleuth @Inject constructor(
    private val gatewaySwitch: GatewaySwitch,
    private val dispatcherProvider: DispatcherProvider,
    private val commonFilesCheck: CommonFilesCheck,
) : Sleuth {

    private val progressPub = MutableStateFlow<Progress.Data?>(Progress.Data())
    override val progress: Flow<Progress.Data?> = progressPub.throttleLatest(250)

    override fun updateProgress(update: (Progress.Data?) -> Progress.Data?) {
        progressPub.value = update(progressPub.value)
    }

    override suspend fun investigate(searchFlow: Flow<APathLookup<*>>): Set<BurstDuplicate.Group> {
        log(TAG) { "investigate(): scanning for burst photo sequences..." }
        updateProgressPrimary(R.string.deduplicator_detection_method_burst_title.toCaString())
        updateProgressSecondary(com.kmtech.spacetidy.common.R.string.general_progress_searching)

        val imageFiles = searchFlow
            .filter { commonFilesCheck.isImage(it) }
            .filter { it.extension?.lowercase() !in setOf("svg", "gif") }
            .toList()

        log(TAG, INFO) { "Found ${imageFiles.size} image candidates for burst detection" }
        updateProgressCount(Progress.Count.Percent(imageFiles.size))

        // Read EXIF timestamps in parallel
        val timestampedItems = imageFiles.asFlow()
            .flatMapMerge(CONCURRENCY) { item ->
                flow {
                    val ts = item.readExifTimestamp()
                    if (ts != null) {
                        log(TAG, VERBOSE) { "EXIF timestamp ${ts.epochSecond}s : ${item.path}" }
                        emit(item to ts)
                    }
                    increaseProgress()
                }
            }
            .flowOn(dispatcherProvider.IO)
            .toList()

        log(TAG, INFO) { "Read EXIF timestamps from ${timestampedItems.size}/${imageFiles.size} images" }

        // Bucket images by 2-second windows (epochSecond / 2)
        val buckets = timestampedItems.groupBy { (_, ts) -> ts.epochSecond / BURST_WINDOW_SECONDS }

        val groups = buckets.values
            .filter { it.size >= 2 }
            .map { bucket ->
                BurstDuplicate.Group(
                    identifier = Duplicate.Group.Id(UUID.randomUUID().toString()),
                    duplicates = bucket.map { (item, ts) ->
                        BurstDuplicate(lookup = item, capturedAt = ts)
                    }.toSet(),
                )
            }
            .toSet()

        log(TAG, INFO) { "BurstSleuth found ${groups.size} burst groups from ${timestampedItems.size} timestamped images" }
        return groups
    }

    private suspend fun APathLookup<*>.readExifTimestamp(): Instant? = try {
        gatewaySwitch.file(lookedUp, readWrite = false).use { handle ->
            handle.source().inputStream().use { stream ->
                val exif = ExifInterface(stream)
                val dateTimeStr = exif.getAttribute(ExifInterface.TAG_DATETIME_ORIGINAL)
                    ?: exif.getAttribute(ExifInterface.TAG_DATETIME)
                    ?: return null

                val subSec = exif.getAttribute(ExifInterface.TAG_SUBSEC_TIME_ORIGINAL)
                    ?: exif.getAttribute(ExifInterface.TAG_SUBSEC_TIME)
                    ?: "0"

                val parsed = runCatching {
                    LocalDateTime.parse(dateTimeStr, EXIF_DATE_FORMAT)
                }.getOrNull() ?: return null

                val millis = subSec.take(3).padEnd(3, '0').toIntOrNull() ?: 0
                parsed.toInstant(ZoneOffset.UTC).plusMillis(millis.toLong())
            }
        }
    } catch (e: IOException) {
        log(TAG, WARN) { "Failed to read EXIF for $path: $e" }
        null
    }

    companion object {
        private const val CONCURRENCY = 8
        private const val BURST_WINDOW_SECONDS = 2L
        private val EXIF_DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy:MM:dd HH:mm:ss")
        private val TAG = logTag("Deduplicator", "Sleuth", "Burst")
    }
}
