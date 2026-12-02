package com.kmtech.spacetidy.systemcleaner.core.filter.stock

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.twotone.LibraryAdd
import androidx.compose.ui.graphics.vector.ImageVector
import dagger.Binds
import dagger.Module
import dagger.Reusable
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import com.kmtech.spacetidy.systemcleaner.R
import com.kmtech.spacetidy.common.areas.DataArea
import com.kmtech.spacetidy.common.ca.CaString
import com.kmtech.spacetidy.common.ca.toCaString
import com.kmtech.spacetidy.common.cache.CacheRepo
import com.kmtech.spacetidy.common.compression.entries
import com.kmtech.spacetidy.common.datastore.value
import com.kmtech.spacetidy.common.debug.logging.Logging.Priority.VERBOSE
import com.kmtech.spacetidy.common.debug.logging.Logging.Priority.WARN
import com.kmtech.spacetidy.common.debug.logging.log
import com.kmtech.spacetidy.common.debug.logging.logTag
import com.kmtech.spacetidy.common.files.APathLookup
import com.kmtech.spacetidy.common.files.GatewaySwitch
import com.kmtech.spacetidy.common.files.copyToAutoClose
import com.kmtech.spacetidy.common.files.core.local.deleteRecursivelySafe
import com.kmtech.spacetidy.common.files.file
import com.kmtech.spacetidy.common.files.inputStream
import com.kmtech.spacetidy.common.files.local.toLocalPath
import com.kmtech.spacetidy.common.files.segs
import com.kmtech.spacetidy.common.hashing.Hasher
import com.kmtech.spacetidy.common.pkgs.PkgRepo
import com.kmtech.spacetidy.common.pkgs.get
import com.kmtech.spacetidy.common.pkgs.isInstalled
import com.kmtech.spacetidy.common.pkgs.pkgops.PkgOps
import com.kmtech.spacetidy.common.sieve.NameCriterium
import com.kmtech.spacetidy.common.sieve.SegmentCriterium
import com.kmtech.spacetidy.common.sieve.TypeCriterium
import com.kmtech.spacetidy.systemcleaner.core.SystemCleanerSettings
import com.kmtech.spacetidy.systemcleaner.core.filter.BaseSystemCleanerFilter
import com.kmtech.spacetidy.systemcleaner.core.filter.SystemCleanerFilter
import com.kmtech.spacetidy.systemcleaner.core.sieve.SystemCrawlerSieve
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import okio.buffer
import okio.source
import java.io.File
import java.util.zip.ZipInputStream
import javax.inject.Inject
import javax.inject.Provider

class SuperfluousApksFilter @Inject constructor(
    private val sieveFactory: SystemCrawlerSieve.Factory,
    private val pkgOps: PkgOps,
    private val pkgRepo: PkgRepo,
    private val gatewaySwitch: GatewaySwitch,
    private val cacheRepo: CacheRepo,
    private val settings: SystemCleanerSettings,
) : BaseSystemCleanerFilter() {

    override val icon: ImageVector = Icons.TwoTone.LibraryAdd

    override suspend fun getLabel(): CaString = R.string.systemcleaner_filter_superfluosapks_label.toCaString()

    override suspend fun getDescription(): CaString = R.string.systemcleaner_filter_superfluosapks_summary.toCaString()

    override suspend fun targetAreas(): Set<DataArea.Type> = setOf(
        DataArea.Type.SDCARD,
        DataArea.Type.PORTABLE,
    )

    private val cacheDir by lazy {
        File(cacheRepo.baseCacheDir, "systemcleaner/filter/superfluousapks").also { dir ->
            dir.mkdirs()
            dir.let { it.listFiles()?.toList() }?.forEach {
                log(TAG, WARN) { "Deleting stale cache data: $it" }
                it.deleteRecursivelySafe()
            }
        }
    }

    private lateinit var sieve: SystemCrawlerSieve
    private var includeSameVersion: Boolean = true

    override suspend fun initialize() {
        includeSameVersion = settings.filterSuperfluosApksIncludeSameVersion.value()
        val config = SystemCrawlerSieve.Config(
            targetTypes = setOf(TypeCriterium.FILE),
            areaTypes = targetAreas(),
            nameCriteria = setOf(
                NameCriterium(".apk", mode = NameCriterium.Mode.End()),
                NameCriterium(".apks", mode = NameCriterium.Mode.End()),
            ),
            pathExclusions = EXCLUSIONS
        )
        sieve = sieveFactory.create(config)
        log(TAG) { "initialized() with $config" }
    }

    override suspend fun match(item: APathLookup<*>): SystemCleanerFilter.Match? {
        val sieveResult = sieve.match(item)
        if (!sieveResult.matches) return null
        log(TAG, VERBOSE) { "Passed sieve, checking $item" }

        val apkInfo = when {
            item.name.endsWith(".apk") -> {
                pkgOps.viewArchive(item.lookedUp)
            }

            item.name.endsWith(".apks") -> withContext(NonCancellable) {
                val checksum = item.file(gatewaySwitch, readWrite = false).source().use {
                    Hasher(Hasher.Type.MD5).calc(it)
                }.format()
                log(TAG, VERBOSE) { "Checksum is $checksum for ${item.path}" }

                val baseNames = setOf("base.apk")

                val extractedDir = File(cacheDir, checksum).also { it.mkdirs() }
                try {
                    val extractedBase = File(extractedDir, "base.apk")

                    if (extractedBase.exists()) {
                        log(TAG, WARN) { "Why do we already have extracted this?: $extractedBase" }
                    } else if (cacheRepo.canSpare(item.size)) {
                        item.file(gatewaySwitch, readWrite = false).source().use { apksSource ->
                            ZipInputStream(apksSource.inputStream()).use { zis ->
                                zis.entries
                                    .find { (_, entry) ->
                                        log(TAG, VERBOSE) { "Checking archive entry: ${item.path}/${entry.name}" }
                                        baseNames.contains(entry.name)
                                    }
                                    ?.let { (stream, _) ->
                                        log(TAG, VERBOSE) { "Extracting to $extractedBase" }
                                        stream.source().buffer().use { it.copyToAutoClose(extractedBase) }
                                    }
                            }
                        }
                        log(TAG, VERBOSE) { "$extractedBase is ${extractedBase.length()}" }
                    } else {
                        log(TAG, WARN) { "Don't have enough cache space to extract $item" }
                    }

                    if (extractedBase.exists()) pkgOps.viewArchive(extractedBase.toLocalPath()) else null
                } finally {
                    extractedDir.deleteRecursivelySafe()
                }
            }

            else -> null
        }

        if (apkInfo == null) {
            log(TAG, WARN) { "Failed to read archive: $item" }
            return null
        }

        log(TAG) { "Checking status for ${apkInfo.packageName} (${apkInfo.versionCode})" }

        // TODO Multiple profiles can't have different versions of the same APK, right?
        // An archived or uninstalled-with-data app still has a version, but the APK may be its only way back
        val installed = pkgRepo.get(apkInfo.id).firstOrNull { it.isInstalled }
        if (installed == null) {
            log(TAG, VERBOSE) {
                "Not superfluous (not installed): ${apkInfo.packageName} (archive=${apkInfo.versionCode})"
            }
            return null
        }

        val superfluos = if (includeSameVersion) {
            installed.versionCode >= apkInfo.versionCode
        } else {
            installed.versionCode > apkInfo.versionCode
        }
        if (superfluos) {
            log(TAG, VERBOSE) {
                "Superfluos: ${installed.packageName} installed=${installed.versionCode}, archive=${apkInfo.versionCode}"
            }
        } else {
            log(TAG, VERBOSE) {
                "Not superfluous (archive is newer): ${installed.packageName} installed=${installed.versionCode}, archive=${apkInfo.versionCode}"
            }
        }
        return if (superfluos) SystemCleanerFilter.Match.Deletion(item) else null
    }

    override suspend fun process(
        matches: Collection<SystemCleanerFilter.Match>
    ): Collection<SystemCleanerFilter.Processed> {
        return matches.filterIsInstance<SystemCleanerFilter.Match.Deletion>().deleteAll(gatewaySwitch)
    }

    override fun toString(): String = "${this::class.simpleName}(${hashCode()})"

    @Reusable
    class Factory @Inject constructor(
        private val settings: SystemCleanerSettings,
        private val filterProvider: Provider<SuperfluousApksFilter>
    ) : SystemCleanerFilter.Factory {
        override suspend fun isEnabled(): Boolean = settings.filterSuperfluosApksEnabled.value()
        override suspend fun create(): SystemCleanerFilter = filterProvider.get()
    }

    @InstallIn(SingletonComponent::class)
    @Module
    abstract class DIM {
        @Binds @IntoSet abstract fun mod(mod: Factory): SystemCleanerFilter.Factory
    }

    companion object {
        private val TAG = logTag("SystemCleaner", "Filter", "SuperfluousApks")
        val EXCLUSIONS = setOf(
            SegmentCriterium(segs("Backup"), mode = SegmentCriterium.Mode.Contain()),
            SegmentCriterium(segs("Backups"), mode = SegmentCriterium.Mode.Contain()),
            SegmentCriterium(segs("Recover"), mode = SegmentCriterium.Mode.Contain()),
            SegmentCriterium(segs("Recovery"), mode = SegmentCriterium.Mode.Contain()),
            SegmentCriterium(segs("TWRP"), mode = SegmentCriterium.Mode.Contain()),
        )
    }
}