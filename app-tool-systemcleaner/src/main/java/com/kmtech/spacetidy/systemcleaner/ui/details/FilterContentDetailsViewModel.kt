package com.kmtech.spacetidy.systemcleaner.ui.details

import androidx.lifecycle.SavedStateHandle
import dagger.hilt.android.lifecycle.HiltViewModel
import com.kmtech.spacetidy.common.coroutine.DispatcherProvider
import com.kmtech.spacetidy.common.debug.logging.Logging.Priority.INFO
import com.kmtech.spacetidy.common.debug.logging.log
import com.kmtech.spacetidy.common.debug.logging.logTag
import com.kmtech.spacetidy.common.files.APath
import com.kmtech.spacetidy.common.flow.SingleEventFlow
import com.kmtech.spacetidy.common.previews.PreviewOptions
import com.kmtech.spacetidy.common.previews.PreviewRoute
import com.kmtech.spacetidy.common.progress.Progress
import com.kmtech.spacetidy.common.uix.PagedDetailsViewModel
import com.kmtech.spacetidy.common.uix.resolveTarget
import com.kmtech.spacetidy.exclusion.ui.ExclusionsListRoute
import com.kmtech.spacetidy.main.core.SDMTool
import com.kmtech.spacetidy.main.core.taskmanager.TaskSubmitter
import com.kmtech.spacetidy.main.core.taskmanager.uniqueTaskResults
import com.kmtech.spacetidy.systemcleaner.core.FilterContent
import com.kmtech.spacetidy.systemcleaner.core.SystemCleaner
import com.kmtech.spacetidy.systemcleaner.core.filter.FilterIdentifier
import com.kmtech.spacetidy.systemcleaner.core.filter.filterIdentifier
import com.kmtech.spacetidy.systemcleaner.core.filter.stock.ScreenshotsFilter
import com.kmtech.spacetidy.systemcleaner.core.filter.stock.TrashedFilter
import com.kmtech.spacetidy.systemcleaner.core.hasData
import com.kmtech.spacetidy.systemcleaner.core.tasks.SystemCleanerProcessingTask
import com.kmtech.spacetidy.systemcleaner.core.tasks.SystemCleanerTask
import com.kmtech.spacetidy.systemcleaner.ui.FilterContentDetailsRoute
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject

@HiltViewModel
class FilterContentDetailsViewModel @Inject constructor(
    handle: SavedStateHandle,
    dispatcherProvider: DispatcherProvider,
    private val systemCleaner: SystemCleaner,
    private val taskSubmitter: TaskSubmitter,
) : PagedDetailsViewModel<FilterContentDetailsRoute, FilterIdentifier>(handle, dispatcherProvider, tag = TAG) {

    val events = SingleEventFlow<Event>()

    init {
        // `mapNotNull { it.data }` skips the null transitions that performScan publishes at
        // the start of a refresh, so navUp fires only on real "drain to empty", not loading.
        autoNavUpOnEmpty(systemCleaner.state.mapNotNull { it.data }.map { it.hasData })

        taskSubmitter.uniqueTaskResults<SystemCleanerTask.Result>(SDMTool.Type.SYSTEMCLEANER)
            .onEach { events.tryEmit(Event.TaskResult(it)) }
            .launchInViewModel()
    }

    val state: StateFlow<State> = routeFlow.filterNotNull().flatMapLatest { route ->
        // Item production excludes progress so high-frequency progress ticks during a scan don't
        // re-sort the filter-content list and re-run resolveTarget. Progress is merged in last (below)
        // as a cheap field swap that preserves the items List instance, letting keyed pager pages skip.
        val itemsState = systemCleaner.state
            .map { it.data }
            .filterNotNull()
            .distinctUntilChanged()
            .map { data ->
                val sortedContents = data.filterContents.sortedByDescending { it.size }

                val availableTarget = resolveTarget(
                    items = sortedContents,
                    requestedTarget = currentTarget ?: route.filterIdentifier,
                    lastPosition = lastPosition,
                    identifierOf = { it.identifier },
                    onPositionTracked = { lastPosition = it },
                )

                State(
                    items = sortedContents,
                    target = availableTarget,
                )
            }

        combine(itemsState, systemCleaner.progress) { base, progress ->
            base.copy(progress = progress)
        }
    }.safeStateIn(
        initialValue = State(),
        onError = { State() },
    )

    fun onPageChanged(identifier: FilterIdentifier) {
        log(TAG) { "onPageChanged($identifier)" }
        currentTarget = identifier
    }

    fun onConfirmDeleteFilter(id: FilterIdentifier) = launch {
        log(TAG, INFO) { "onConfirmDeleteFilter($id)" }
        val data = systemCleaner.state.first().data ?: return@launch
        if (data.filterContents.none { it.identifier == id }) return@launch
        taskSubmitter.submit(SystemCleanerProcessingTask(targetFilters = setOf(id)))
    }

    fun onConfirmDeleteFiles(id: FilterIdentifier, paths: Set<APath>) = launch {
        log(TAG, INFO) { "onConfirmDeleteFiles($id, ${paths.size})" }
        if (paths.isEmpty()) return@launch
        val data = systemCleaner.state.first().data ?: return@launch
        val fc = data.filterContents.firstOrNull { it.identifier == id } ?: return@launch
        val livePaths = fc.items.map { it.path }.toSet()
        val validPaths = paths intersect livePaths
        if (validPaths.isEmpty()) return@launch
        taskSubmitter.submit(
            SystemCleanerProcessingTask(
                targetFilters = setOf(id),
                targetContent = validPaths,
            ),
        )
    }

    fun onExcludeFilter(id: FilterIdentifier) = launch {
        log(TAG, INFO) { "onExcludeFilter($id)" }
        val data = systemCleaner.state.first().data ?: return@launch
        val fc = data.filterContents.firstOrNull { it.identifier == id } ?: return@launch
        val paths = fc.items.map { it.path }.toSet()
        if (paths.isEmpty()) return@launch
        val undo = systemCleaner.exclude(id, paths)
        // Skip the "0 exclusions created" snackbar when every path was already excluded (save dedups
        // to empty), matching the list VM's guard. (was BUG-FIXME-4)
        if (undo.exclusionIds.isEmpty()) return@launch
        events.tryEmit(
            Event.ExclusionsCreated(
                count = undo.exclusionIds.size,
                undo = undo,
                restoreTarget = id,
            ),
        )
    }

    fun onExcludeFiles(id: FilterIdentifier, paths: Set<APath>) = launch {
        log(TAG, INFO) { "onExcludeFiles($id, ${paths.size})" }
        if (paths.isEmpty()) return@launch
        val data = systemCleaner.state.first().data ?: return@launch
        val fc = data.filterContents.firstOrNull { it.identifier == id } ?: return@launch
        val livePaths = fc.items.map { it.path }.toSet()
        val validPaths = paths intersect livePaths
        if (validPaths.isEmpty()) return@launch
        systemCleaner.exclude(id, validPaths)
        events.tryEmit(Event.SelectionExclusionsCreated(validPaths.size))
    }

    fun onShowExclusions() {
        navTo(ExclusionsListRoute)
    }

    fun onUndoExclude(undo: SystemCleaner.ExclusionUndo, restoreTarget: FilterIdentifier) = launch {
        log(TAG, INFO) { "onUndoExclude(${undo.exclusionIds.size}, restore=$restoreTarget)" }
        currentTarget = restoreTarget
        systemCleaner.undoExclude(undo)
    }

    fun onPreviewFile(filterId: FilterIdentifier, path: APath) {
        log(TAG, INFO) { "onPreviewFile($filterId, $path)" }
        val supportsPreview = filterId == TrashedFilter::class.filterIdentifier ||
            filterId == ScreenshotsFilter::class.filterIdentifier
        if (!supportsPreview) return
        navTo(PreviewRoute(options = PreviewOptions(path)))
    }

    data class State(
        val items: List<FilterContent> = emptyList(),
        val target: FilterIdentifier? = null,
        val progress: Progress.Data? = null,
    )

    sealed interface Event {
        data class TaskResult(val result: SystemCleanerTask.Result) : Event
        data class ExclusionsCreated(
            val count: Int,
            val undo: SystemCleaner.ExclusionUndo,
            val restoreTarget: FilterIdentifier,
        ) : Event

        data class SelectionExclusionsCreated(val count: Int) : Event
    }

    companion object {
        private val TAG = logTag("SystemCleaner", "Details", "ViewModel")
    }
}
