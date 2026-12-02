package com.kmtech.spacetidy.systemcleaner.core

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import com.kmtech.spacetidy.common.ca.CaString
import com.kmtech.spacetidy.common.ca.caString
import com.kmtech.spacetidy.common.coroutine.AppScope
import com.kmtech.spacetidy.common.debug.logging.Logging.Priority.ERROR
import com.kmtech.spacetidy.common.debug.logging.Logging.Priority.INFO
import com.kmtech.spacetidy.common.debug.logging.Logging.Priority.VERBOSE
import com.kmtech.spacetidy.common.debug.logging.Logging.Priority.WARN
import com.kmtech.spacetidy.common.debug.logging.asLog
import com.kmtech.spacetidy.common.debug.logging.log
import com.kmtech.spacetidy.common.debug.logging.logTag
import com.kmtech.spacetidy.common.files.APath
import com.kmtech.spacetidy.common.files.GatewaySwitch
import com.kmtech.spacetidy.common.files.PathException
import com.kmtech.spacetidy.common.files.isAncestorOf
import com.kmtech.spacetidy.common.files.matches
import com.kmtech.spacetidy.common.flow.replayingShare
import com.kmtech.spacetidy.common.forensics.FileForensics
import com.kmtech.spacetidy.common.pkgs.pkgops.PkgOps
import com.kmtech.spacetidy.common.progress.Progress
import com.kmtech.spacetidy.common.progress.updateProgressPrimary
import com.kmtech.spacetidy.common.progress.updateProgressSecondary
import com.kmtech.spacetidy.common.progress.withProgress
import com.kmtech.spacetidy.common.root.RootManager
import com.kmtech.spacetidy.common.sharedresource.SharedResource
import com.kmtech.spacetidy.common.sharedresource.keepResourceHoldersAlive
import com.kmtech.spacetidy.exclusion.core.ExclusionManager
import com.kmtech.spacetidy.exclusion.core.types.Exclusion
import com.kmtech.spacetidy.exclusion.core.types.ExclusionId
import com.kmtech.spacetidy.exclusion.core.types.PathExclusion
import com.kmtech.spacetidy.main.core.SDMTool
import com.kmtech.spacetidy.systemcleaner.core.filter.FilterIdentifier
import com.kmtech.spacetidy.systemcleaner.core.filter.FilterSource
import com.kmtech.spacetidy.systemcleaner.core.filter.SystemCleanerFilter
import com.kmtech.spacetidy.systemcleaner.core.filter.excludeNestedLookups
import com.kmtech.spacetidy.systemcleaner.core.tasks.SystemCleanerOneClickTask
import com.kmtech.spacetidy.systemcleaner.core.tasks.SystemCleanerProcessingTask
import com.kmtech.spacetidy.systemcleaner.core.tasks.SystemCleanerScanTask
import com.kmtech.spacetidy.systemcleaner.core.tasks.SystemCleanerSchedulerTask
import com.kmtech.spacetidy.systemcleaner.core.tasks.SystemCleanerTask
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Provider
import javax.inject.Singleton

@Singleton
class SystemCleaner @Inject constructor(
    @AppScope private val appScope: CoroutineScope,
    private val fileForensics: FileForensics,
    private val gatewaySwitch: GatewaySwitch,
    private val crawler: SystemCrawler,
    private val exclusionManager: ExclusionManager,
    private val filterSourceProvider: Provider<FilterSource>,
    private val pkgOps: PkgOps,
    rootManager: RootManager,
) : SDMTool, Progress.Client {

    override val sharedResource = SharedResource.createKeepAlive(TAG, appScope)

    private val progressPub = MutableStateFlow<Progress.Data?>(null)
    override val progress: Flow<Progress.Data?> = progressPub
    override fun updateProgress(update: (Progress.Data?) -> Progress.Data?) {
        progressPub.value = update(progressPub.value)
    }

    private val internalData = MutableStateFlow(null as Data?)

    override val type: SDMTool.Type = SDMTool.Type.SYSTEMCLEANER

    override val state: Flow<State> = combine(
        internalData,
        progress,
        rootManager.useRoot,
    ) { data, progress, useRoot ->
        State(
            data = data,
            progress = progress,
            areSystemFilterAvailable = useRoot,
        )
    }.replayingShare(appScope)

    private val toolLock = Mutex()

    /** Drops the current scan results (and only those — progress, settings and task history are unaffected). */
    suspend fun discardScanData() = toolLock.withLock {
        log(TAG) { "discardScanData()" }
        internalData.value = null
    }

    override suspend fun submit(task: SDMTool.Task): SDMTool.Task.Result = toolLock.withLock {
        task as SystemCleanerTask
        log(TAG) { "submit($task) starting..." }
        updateProgress { Progress.Data() }

        try {
            val result = keepResourceHoldersAlive(fileForensics, gatewaySwitch, pkgOps) {
                when (task) {
                    is SystemCleanerScanTask -> performScan(task)
                    is SystemCleanerProcessingTask -> performProcessing(task)
                    is SystemCleanerSchedulerTask -> {
                        performScan()
                        performProcessing().let {
                            SystemCleanerSchedulerTask.Success(
                                affectedSpace = it.affectedSpace,
                                affectedPaths = it.affectedPaths
                            )
                        }
                    }

                    is SystemCleanerOneClickTask -> {
                        performScan()
                        performProcessing().let {
                            SystemCleanerOneClickTask.Success(
                                affectedSpace = it.affectedSpace,
                                affectedPaths = it.affectedPaths
                            )
                        }
                    }
                }
            }
            log(TAG, INFO) { "submit($task) finished: $result" }
            result
        } finally {
            updateProgress { null }
        }
    }

    private suspend fun performScan(
        task: SystemCleanerScanTask = SystemCleanerScanTask()
    ): SystemCleanerScanTask.Success {
        log(TAG, VERBOSE) { "performScan(): $task" }
        updateProgressPrimary(com.kmtech.spacetidy.common.R.string.general_progress_searching)

        internalData.value = null
        val filterSource = filterSourceProvider.get()
        val results = crawler.withProgress(this) {
            crawl(filterSource.create(onlyEnabled = true))
        }

        log(TAG) { "Warming up fields..." }
        results.forEach { it.size }
        log(TAG) { "Field warm up done." }

        val data = Data(
            filterContents = results
        )
        internalData.value = data

        return data.toScanSuccess()
    }

    private suspend fun performProcessing(
        task: SystemCleanerProcessingTask = SystemCleanerProcessingTask()
    ): SystemCleanerProcessingTask.Success {
        log(TAG, VERBOSE) { "performProcessing(): $task" }

        val snapshot = internalData.value ?: throw IllegalStateException("Data is null")

        val processedContents = mutableMapOf<FilterContent, Set<SystemCleanerFilter.Match>>()

        val targetFilters = task.targetFilters ?: snapshot.filterContents.map { it.identifier }
        val filterSource = filterSourceProvider.get()
        val filters = filterSource.create(onlyEnabled = false)

        targetFilters.forEach { targetIdentifier ->
            val filterContent = snapshot.filterContents.single { it.identifier == targetIdentifier }
            updateProgressPrimary(caString { filterContent.label.get(it) })

            val filter = filters.singleOrNull { it.identifier == targetIdentifier }
                ?: throw IllegalStateException("No filter matches $targetIdentifier")

            val processed = mutableSetOf<SystemCleanerFilter.Match>()
            val targetMatches = filterContent.items.filter {
                task.targetContent == null || task.targetContent.contains(it.path)
            }

            filter.withProgress(
                client = this,
                onUpdate = { old, new ->
                    old?.copy(
                        secondary = new?.primary ?: CaString.EMPTY,
                        count = new?.count ?: Progress.Data().count,
                    )
                },
            ) {
                try {
                    val results = process(targetMatches)
                    log(TAG) { "Processed ${targetMatches.size} for ${filter.identifier}!" }
                    processed.addAll(results.filter { it.success }.map { it.match })
                    results.filter { !it.success }.forEach { log(TAG, WARN) { "Failed to process $it" } }
                } catch (e: PathException) {
                    log(TAG, ERROR) { "Failed to process for ${filter.identifier}: ${e.asLog()}" }
                }
            }

            processedContents[filterContent] = processed
        }

        updateProgressPrimary(com.kmtech.spacetidy.common.R.string.general_progress_loading)
        updateProgressSecondary(CaString.EMPTY)

        var gainedContentSize = 0L
        val processedContent = mutableSetOf<APath>()

        internalData.value = snapshot.copy(
            filterContents = snapshot.filterContents
                .map { filterContent ->
                    when {
                        processedContents.containsKey(filterContent) -> filterContent.copy(
                            items = filterContent.items.filter { contentItem ->
                                val isProcessed = processedContents[filterContent]!!.any { processed ->
                                    processed.path.isAncestorOf(contentItem.path) || processed.path.matches(contentItem.path)
                                }
                                if (isProcessed) {
                                    gainedContentSize += contentItem.expectedGain
                                    processedContent.add(contentItem.path)
                                }
                                !isProcessed
                            }
                        )

                        else -> filterContent
                    }
                }
                .filter { it.items.isNotEmpty() }
        )

        return SystemCleanerProcessingTask.Success(
            affectedSpace = gainedContentSize,
            affectedPaths = processedContent,
        )
    }

    suspend fun exclude(identifier: FilterIdentifier, exclusionTargets: Set<APath>): ExclusionUndo = toolLock.withLock {
        log(TAG) { "exclude(): $identifier, ${exclusionTargets.size}" }
        val exclusions = exclusionTargets.map {
            PathExclusion(
                path = it,
                tags = setOf(Exclusion.Tag.SYSTEMCLEANER),
            )
        }.toSet()
        val saved = exclusionManager.save(exclusions)

        val snapshot = internalData.value!!
        val updated = snapshot.copy(
            filterContents = snapshot.filterContents
                .map { it.copy(items = exclusions.excludeNestedLookups(it.items)) }
                .filter { it.items.isNotEmpty() }
        )
        internalData.value = updated

        ExclusionUndo(
            exclusionIds = saved.map { it.id }.toSet(),
            previousData = snapshot,
            postExcludeData = updated,
        )
    }

    suspend fun undoExclude(handle: ExclusionUndo) = toolLock.withLock {
        log(TAG, INFO) { "undoExclude(${handle.exclusionIds})" }
        if (handle.exclusionIds.isNotEmpty()) {
            exclusionManager.remove(handle.exclusionIds)
        }
        if (internalData.value === handle.postExcludeData) {
            internalData.value = handle.previousData
        } else {
            log(TAG, WARN) { "undoExclude: state moved on, only removed exclusions" }
        }
    }

    data class ExclusionUndo(
        val exclusionIds: Set<ExclusionId>,
        internal val previousData: Data,
        internal val postExcludeData: Data,
    )

    data class State(
        val data: Data?,
        val progress: Progress.Data?,
        val areSystemFilterAvailable: Boolean,
    ) : SDMTool.State

    data class Data(
        val filterContents: Collection<FilterContent>
    ) {
        val totalSize: Long get() = filterContents.sumOf { it.size }
        val totalCount: Int get() = filterContents.sumOf { it.items.size }

        /** Live scan summary. Single source of truth shared with [performScan] and the dashboard card. */
        fun toScanSuccess() = SystemCleanerScanTask.Success(
            itemCount = totalCount,
            recoverableSpace = totalSize,
        )
    }

    @InstallIn(SingletonComponent::class)
    @Module
    abstract class DIM {
        @Binds @IntoSet abstract fun mod(mod: SystemCleaner): SDMTool
    }

    companion object {
        private val TAG = logTag("SystemCleaner")
    }
}