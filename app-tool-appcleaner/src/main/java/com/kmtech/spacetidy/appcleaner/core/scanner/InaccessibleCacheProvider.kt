package com.kmtech.spacetidy.appcleaner.core.scanner

import dagger.Reusable
import com.kmtech.spacetidy.common.debug.logging.Logging.Priority.ERROR
import com.kmtech.spacetidy.common.debug.logging.Logging.Priority.WARN
import com.kmtech.spacetidy.common.debug.logging.asLog
import com.kmtech.spacetidy.common.debug.logging.log
import com.kmtech.spacetidy.common.debug.logging.logTag
import com.kmtech.spacetidy.common.files.APath
import com.kmtech.spacetidy.common.files.core.local.File
import com.kmtech.spacetidy.common.files.local.toLocalPath
import com.kmtech.spacetidy.common.hasApiLevel
import com.kmtech.spacetidy.common.pkgs.features.Installed
import com.kmtech.spacetidy.common.pkgs.isSystemApp
import com.kmtech.spacetidy.common.storage.StorageId
import com.kmtech.spacetidy.common.storage.StorageStatsManager2
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import javax.inject.Inject


@Reusable
class InaccessibleCacheProvider @Inject constructor(
    private val storageStatsManager: StorageStatsManager2,
) {

    suspend fun determineCache(pkg: Installed): InaccessibleCache? {
        val applicationInfo = pkg.applicationInfo

        if (applicationInfo == null) {
            log(TAG, WARN) { "Application info was NULL for ${pkg.id}" }
            return null
        }

        val storageStats = try {
            storageStatsManager.queryStatsForPkg(
                StorageId(internalId = null, externalId = applicationInfo.storageUuid),
                pkg,
            )
        } catch (e: SecurityException) {
            log(TAG, WARN) { "Don't have permission to query app size for ${pkg.id}: $e" }
            return null
        } catch (e: Exception) {
            // Don't swallow cancellation of our own scope: callers poll this in a loop under a
            // deadline, and a null here means "query failed", not "we gave up waiting".
            currentCoroutineContext().ensureActive()
            log(TAG, ERROR) { "Unexpected error when querying app size for ${pkg.id}: ${e.asLog()}" }
            return null
        }

        return InaccessibleCache(
            pkg.installId,
            isSystemApp = pkg.isSystemApp,
            itemCount = 2,
            totalSize = storageStats.cacheBytes,
            publicSize = if (hasApiLevel(31)) {
                @Suppress("NewApi")
                storageStats.externalCacheBytes
            } else null,
            theoreticalPaths = pkg.genTheoreticalPaths(),
        )
    }

    // Per-user cache locations are built from fixed Android layout roots, keyed on the handle id —
    // Environment APIs can't express another user's paths, so the literals are intentional.
    @Suppress("SdCardPath")
    private fun Installed.genTheoreticalPaths() = mutableSetOf<APath>().apply {
        add(File("/storage/emulated/${userHandle.handleId}/Android/data/${id.name}/cache").toLocalPath())
        add(File("/data/user/${userHandle.handleId}/${id.name}/cache").toLocalPath())
    }

    companion object {
        val TAG = logTag("AppCleaner", "Scanner", "Inaccessible")
    }
}