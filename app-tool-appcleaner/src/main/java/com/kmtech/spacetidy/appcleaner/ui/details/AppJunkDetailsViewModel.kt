package com.kmtech.spacetidy.appcleaner.ui.details

import androidx.lifecycle.SavedStateHandle
import dagger.hilt.android.lifecycle.HiltViewModel
import com.kmtech.spacetidy.appcleaner.core.AppCleaner
import com.kmtech.spacetidy.appcleaner.core.AppJunk
import com.kmtech.spacetidy.appcleaner.core.forensics.ExpendablesFilterIdentifier
import com.kmtech.spacetidy.appcleaner.core.hasData
import com.kmtech.spacetidy.appcleaner.core.tasks.AppCleanerTask
import com.kmtech.spacetidy.appcleaner.ui.AppJunkDetailsRoute
import com.kmtech.spacetidy.common.coroutine.DispatcherProvider
import com.kmtech.spacetidy.common.debug.logging.Logging.Priority.INFO
import com.kmtech.spacetidy.common.debug.logging.log
import com.kmtech.spacetidy.common.debug.logging.logTag
import com.kmtech.spacetidy.common.files.APath
import com.kmtech.spacetidy.common.flow.SingleEventFlow
import com.kmtech.spacetidy.common.navigation.routes.UpgradeRoute
import com.kmtech.spacetidy.common.pkgs.features.InstallId
import com.kmtech.spacetidy.common.progress.Progress
import com.kmtech.spacetidy.common.uix.PagedDetailsViewModel
import com.kmtech.spacetidy.common.uix.resolveTarget
import com.kmtech.spacetidy.common.upgrade.UpgradeRepo
import com.kmtech.spacetidy.common.upgrade.isProForUi
import com.kmtech.spacetidy.exclusion.ui.ExclusionsListRoute
import com.kmtech.spacetidy.main.core.SDMTool
import com.kmtech.spacetidy.main.core.taskmanager.TaskSubmitter
import com.kmtech.spacetidy.main.core.taskmanager.uniqueTaskResults
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@HiltViewModel
class AppJunkDetailsViewModel @Inject constructor(
    handle: SavedStateHandle,
    dispatcherProvider: DispatcherProvider,
    private val appCleaner: AppCleaner,
    private val taskSubmitter: TaskSubmitter,
    private val upgradeRepo: UpgradeRepo,
) : PagedDetailsViewModel<AppJunkDetailsRoute, InstallId>(handle, dispatcherProvider, tag = TAG) {

    val events = SingleEventFlow<Event>()

    private val collapsedByJunk =
        MutableStateFlow<Map<InstallId, Set<ExpendablesFilterIdentifier>>>(emptyMap())

    init {
        // `mapNotNull { it.data }` skips the null transitions that performScan publishes at
        // the start of a refresh, so navUp fires only on real "drain to empty", not loading.
        autoNavUpOnEmpty(appCleaner.state.mapNotNull { it.data }.map { it.hasData })

        taskSubmitter.uniqueTaskResults<AppCleanerTask.Result>(SDMTool.Type.APPCLEANER)
            .onEach { events.tryEmit(Event.TaskResult(it)) }
            .launchInViewModel()
    }

    val state: StateFlow<State> = routeFlow.filterNotNull().flatMapLatest { route ->
        // Item production excludes progress so high-frequency progress ticks during a scan don't
        // re-sort the junk list and re-run resolveTarget. Progress is merged in last (below) as a
        // cheap field swap that preserves the items List instance, letting keyed pager pages skip.
        val itemsState = combine(
            appCleaner.state.map { it.data }.filterNotNull().distinctUntilChanged(),
            collapsedByJunk,
        ) { data, collapsed ->
            // Drop fully-empty junks left over after path-only `appCleaner.exclude(installId, paths)`
            // calls — backend doesn't filter them out, so without this the pager would show ghost
            // zero-junk pages.
            val visible = data.junks
                .filter { !it.isEmpty() }
                .sortedByDescending { it.size }

            val availableTarget = resolveTarget(
                items = visible,
                requestedTarget = currentTarget ?: route.identifier,
                lastPosition = lastPosition,
                identifierOf = { it.identifier },
                onPositionTracked = { lastPosition = it },
            )

            State(
                items = visible,
                target = availableTarget,
                collapsedByJunk = collapsed,
            )
        }

        combine(itemsState, appCleaner.progress) { base, progress ->
            base.copy(progress = progress)
        }
    }.safeStateIn(
        initialValue = State(),
        onError = { State() },
    )

    fun onPageChanged(identifier: InstallId) {
        log(TAG) { "onPageChanged($identifier)" }
        currentTarget = identifier
    }

    fun onToggleCategoryCollapse(installId: InstallId, category: ExpendablesFilterIdentifier) {
        collapsedByJunk.update { current ->
            val existing = current[installId].orEmpty()
            val next = if (category in existing) existing - category else existing + category
            current + (installId to next)
        }
    }

    fun requestDelete(spec: DeleteSpec) = launch {
        log(TAG, INFO) { "requestDelete($spec)" }
        if (!upgradeRepo.isProForUi()) {
            navTo(UpgradeRoute())
            return@launch
        }
        val junk = currentJunk(spec.installId) ?: return@launch
        if (!isSpecExecutable(spec, junk)) return@launch
        events.tryEmit(Event.ConfirmDelete(spec))
    }

    fun confirmDelete(spec: DeleteSpec) = launch {
        log(TAG, INFO) { "confirmDelete($spec)" }
        if (!upgradeRepo.isProForUi()) {
            navTo(UpgradeRoute())
            return@launch
        }
        val junk = currentJunk(spec.installId) ?: return@launch
        val task = buildAppCleanerTask(spec, junk) ?: return@launch
        taskSubmitter.submit(task)
    }

    fun onExcludeJunk(installId: InstallId) = launch {
        log(TAG, INFO) { "onExcludeJunk($installId)" }
        val junk = currentJunk(installId) ?: return@launch
        val undo = appCleaner.exclude(setOf(junk.identifier))
        events.tryEmit(
            Event.HeaderExclusionCreated(
                count = undo.exclusionIds.size,
                undo = undo,
                restoreTarget = installId,
            ),
        )
    }

    fun onExcludeSelectedFiles(installId: InstallId, paths: Set<APath>) = launch {
        log(TAG, INFO) { "onExcludeSelectedFiles($installId, ${paths.size})" }
        if (paths.isEmpty()) return@launch
        val junk = currentJunk(installId) ?: return@launch
        val livePaths = junk.expendables?.values?.flatten()?.map { it.path }?.toSet().orEmpty()
        val validPaths = paths intersect livePaths
        if (validPaths.isEmpty()) return@launch
        appCleaner.exclude(junk.identifier, validPaths)
        events.tryEmit(Event.SelectionExclusionsCreated(validPaths.size))
    }

    fun onUndoExclude(undo: AppCleaner.ExclusionUndo, restoreTarget: InstallId) = launch {
        log(TAG, INFO) { "onUndoExclude(${undo.exclusionIds.size}, restore=$restoreTarget)" }
        currentTarget = restoreTarget
        appCleaner.undoExclude(undo)
    }

    fun onShowExclusions() {
        navTo(ExclusionsListRoute)
    }

    private suspend fun currentJunk(installId: InstallId): AppJunk? {
        val data = appCleaner.state.first().data ?: return null
        return data.junks.firstOrNull { it.identifier == installId }
    }

    private fun isSpecExecutable(spec: DeleteSpec, junk: AppJunk): Boolean = when (spec) {
        is DeleteSpec.WholeJunk -> !junk.isEmpty()
        is DeleteSpec.Inaccessible -> junk.inaccessibleCache != null
        is DeleteSpec.Category -> junk.expendables?.get(spec.category)?.isNotEmpty() == true
        is DeleteSpec.SingleFile ->
            junk.expendables?.get(spec.category)?.any { it.path == spec.path } == true
        is DeleteSpec.SelectedFiles -> {
            val livePaths = junk.expendables?.values?.flatten()?.map { it.path }?.toSet().orEmpty()
            (spec.paths intersect livePaths).isNotEmpty()
        }
    }

    data class State(
        val items: List<AppJunk> = emptyList(),
        val target: InstallId? = null,
        val progress: Progress.Data? = null,
        val collapsedByJunk: Map<InstallId, Set<ExpendablesFilterIdentifier>> = emptyMap(),
    )

    sealed interface Event {
        data class TaskResult(val result: AppCleanerTask.Result) : Event
        data class ConfirmDelete(val spec: DeleteSpec) : Event
        data class HeaderExclusionCreated(
            val count: Int,
            val undo: AppCleaner.ExclusionUndo,
            val restoreTarget: InstallId,
        ) : Event
        data class SelectionExclusionsCreated(val count: Int) : Event
    }

    companion object {
        private val TAG = logTag("AppCleaner", "Details", "ViewModel")
    }
}
