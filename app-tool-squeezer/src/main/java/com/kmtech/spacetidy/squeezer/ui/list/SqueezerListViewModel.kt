package com.kmtech.spacetidy.squeezer.ui.list

import dagger.hilt.android.lifecycle.HiltViewModel
import com.kmtech.spacetidy.common.compose.snackbar.ToolListEvent
import com.kmtech.spacetidy.common.coroutine.DispatcherProvider
import com.kmtech.spacetidy.common.datastore.value
import com.kmtech.spacetidy.common.debug.logging.Logging.Priority.INFO
import com.kmtech.spacetidy.common.debug.logging.log
import com.kmtech.spacetidy.common.debug.logging.logTag
import com.kmtech.spacetidy.common.flow.SingleEventFlow
import com.kmtech.spacetidy.common.navigation.routes.UpgradeRoute
import com.kmtech.spacetidy.common.previews.PreviewOptions
import com.kmtech.spacetidy.common.previews.PreviewRoute
import com.kmtech.spacetidy.common.progress.Progress
import com.kmtech.spacetidy.common.ui.LayoutMode
import com.kmtech.spacetidy.common.uix.ViewModel4
import com.kmtech.spacetidy.common.upgrade.UpgradeRepo
import com.kmtech.spacetidy.common.upgrade.isProForUi
import com.kmtech.spacetidy.exclusion.ui.ExclusionsListRoute
import com.kmtech.spacetidy.main.core.taskmanager.TaskSubmitter
import com.kmtech.spacetidy.squeezer.core.CompressibleMedia
import com.kmtech.spacetidy.squeezer.core.Squeezer
import com.kmtech.spacetidy.squeezer.core.SqueezerSettings
import com.kmtech.spacetidy.squeezer.core.hasData
import com.kmtech.spacetidy.squeezer.core.tasks.SqueezerProcessTask
import com.kmtech.spacetidy.squeezer.core.tasks.SqueezerTask
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.take
import javax.inject.Inject

@HiltViewModel
class SqueezerListViewModel @Inject constructor(
    dispatcherProvider: DispatcherProvider,
    private val squeezer: Squeezer,
    private val settings: SqueezerSettings,
    private val taskSubmitter: TaskSubmitter,
    private val upgradeRepo: UpgradeRepo,
) : ViewModel4(dispatcherProvider, tag = TAG) {

    init {
        squeezer.state
            .map { it.data }
            .drop(1)
            .filterNotNull()
            .filter { !it.hasData }
            .take(1)
            .onEach {
                log(TAG, INFO) { "Data drained, popping back stack" }
                navUp()
            }
            .launchIn(vmScope)
    }

    val events = SingleEventFlow<Event>()

    // Media production excludes progress/layout/quality so high-frequency progress ticks during
    // compression don't re-sort the whole media list. Those fields are merged in last (below) as a
    // cheap field swap that preserves the media List instance, letting keyed lazy rows skip.
    private val mediaState = squeezer.state
        .map { it.data }
        .distinctUntilChanged()
        .map { data -> State(media = data?.media?.sortedByDescending { it.size }) }

    val state: StateFlow<State> = combine(
        mediaState,
        squeezer.progress,
        settings.layoutMode.flow,
        settings.compressionQuality.flow,
    ) { base, progress, layoutMode, quality ->
        base.copy(progress = progress, layoutMode = layoutMode, quality = quality)
    }.safeStateIn(
        initialValue = State(),
        onError = { State() },
    )

    data class State(
        val media: List<CompressibleMedia>? = null,
        val progress: Progress.Data? = null,
        val layoutMode: LayoutMode = LayoutMode.LINEAR,
        val quality: Int = SqueezerSettings.DEFAULT_QUALITY,
    )

    sealed interface Event {
        data class ConfirmCompression(
            val items: List<CompressibleMedia>,
            val quality: Int,
        ) : Event

        data class ExclusionsCreated(override val count: Int) : Event, ToolListEvent.ShowExclusionsCreated

        data class TaskResult(override val result: SqueezerTask.Result) : Event, ToolListEvent.ShowTaskResult
    }

    fun compressAll() = launch {
        log(TAG, INFO) { "compressAll()" }
        val media = state.value.media ?: return@launch
        if (media.isEmpty()) return@launch
        compress(media.map { it.identifier }.toSet())
    }

    fun compress(
        ids: Set<CompressibleMedia.Id>,
        confirmed: Boolean = false,
        qualityOverride: Int? = null,
    ) = launch {
        log(TAG, INFO) { "compress(): ${ids.size} confirmed=$confirmed" }

        val current = state.value.media ?: return@launch
        val items = current.filter { it.identifier in ids }
        if (items.isEmpty()) return@launch

        val quality = qualityOverride ?: settings.compressionQuality.value()

        if (!confirmed) {
            events.tryEmit(Event.ConfirmCompression(items, quality))
            return@launch
        }

        if (!upgradeRepo.isProForUi()) {
            navTo(UpgradeRoute())
            return@launch
        }

        val mode: SqueezerProcessTask.TargetMode = SqueezerProcessTask.TargetMode.Selected(
            targets = ids,
        )

        val result = taskSubmitter.submit(
            SqueezerProcessTask(mode = mode, qualityOverride = qualityOverride),
        ) as SqueezerTask.Result
        events.tryEmit(Event.TaskResult(result))
    }

    /** Starts a one-item trial only after the rewarded SDK reports that the reward was earned. */
    fun compressRewardedTrial(id: CompressibleMedia.Id, quality: Int) = launch {
        val item = state.value.media?.singleOrNull { it.identifier == id } ?: return@launch
        log(TAG, INFO) { "compressRewardedTrial(): ${item.identifier}" }

        val mode = SqueezerProcessTask.TargetMode.Selected(targets = setOf(id))
        val result = taskSubmitter.submit(
            SqueezerProcessTask(mode = mode, qualityOverride = quality),
        ) as SqueezerTask.Result
        events.tryEmit(Event.TaskResult(result))
    }

    fun exclude(ids: Set<CompressibleMedia.Id>) = launch {
        log(TAG, INFO) { "exclude(): ${ids.size}" }
        // Use the saved-exclusion count rather than the requested-ids count so the snackbar
        // matches what was actually persisted. ExclusionManager.save() drops duplicates that
        // are already excluded, and `Squeezer.exclude` itself drops ids no longer in the
        // current data snapshot.
        val savedIds = squeezer.exclude(ids)
        events.tryEmit(Event.ExclusionsCreated(savedIds.size))
    }

    fun toggleLayoutMode() = launch {
        log(TAG) { "toggleLayoutMode()" }
        when (settings.layoutMode.value()) {
            LayoutMode.LINEAR -> settings.layoutMode.value(LayoutMode.GRID)
            LayoutMode.GRID -> settings.layoutMode.value(LayoutMode.LINEAR)
        }
    }

    fun openPreview(media: CompressibleMedia) {
        log(TAG) { "openPreview(${media.identifier})" }
        navTo(PreviewRoute(options = PreviewOptions(paths = listOf(media.path))))
    }

    fun openExclusionsList() {
        log(TAG) { "openExclusionsList()" }
        navTo(ExclusionsListRoute)
    }

    companion object {
        private val TAG = logTag("Squeezer", "List", "ViewModel")
    }
}
