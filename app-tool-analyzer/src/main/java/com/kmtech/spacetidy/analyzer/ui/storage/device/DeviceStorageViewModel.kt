package com.kmtech.spacetidy.analyzer.ui.storage.device

import dagger.hilt.android.lifecycle.HiltViewModel
import com.kmtech.spacetidy.analyzer.core.Analyzer
import com.kmtech.spacetidy.analyzer.core.AnalyzerSettings
import com.kmtech.spacetidy.analyzer.core.device.DeviceStorage
import com.kmtech.spacetidy.analyzer.core.device.DeviceStorageScanTask
import com.kmtech.spacetidy.analyzer.ui.StorageContentRoute
import com.kmtech.spacetidy.common.WebpageTool
import com.kmtech.spacetidy.common.coroutine.DispatcherProvider
import com.kmtech.spacetidy.common.debug.logging.log
import com.kmtech.spacetidy.common.datastore.value
import com.kmtech.spacetidy.common.debug.logging.logTag
import com.kmtech.spacetidy.common.flow.intervalFlow
import com.kmtech.spacetidy.common.navigation.routes.UpgradeRoute
import com.kmtech.spacetidy.common.progress.Progress
import com.kmtech.spacetidy.common.uix.ViewModel4
import com.kmtech.spacetidy.common.upgrade.UpgradeRepo
import com.kmtech.spacetidy.setup.SetupRoute
import com.kmtech.spacetidy.stats.core.SpaceHistoryRepo
import com.kmtech.spacetidy.stats.core.db.SpaceSnapshotEntity
import com.kmtech.spacetidy.stats.ui.SpaceHistoryRoute
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.take
import java.time.Duration
import java.time.Instant
import javax.inject.Inject
import kotlin.time.Duration.Companion.hours

@HiltViewModel
class DeviceStorageViewModel @Inject constructor(
    dispatcherProvider: DispatcherProvider,
    private val analyzer: Analyzer,
    private val analyzerSettings: AnalyzerSettings,
    spaceHistoryRepo: SpaceHistoryRepo,
    upgradeRepo: UpgradeRepo,
    private val webpageTool: WebpageTool,
) : ViewModel4(dispatcherProvider, tag = TAG) {

    init {
        analyzer.data
            .take(1)
            .filter { it.storages.isEmpty() }
            .onEach { analyzer.submit(DeviceStorageScanTask()) }
            .launchInViewModel()
    }

    // Storage-row production excludes progress so high-frequency progress ticks during a scan don't
    // rebuild every storage Row. Progress is merged in the outer combine (below) as a cheap field
    // swap that preserves the storages List instance.
    private val storagesState = combine(
        analyzer.data,
        intervalFlow(1.hours).flatMapLatest {
            spaceHistoryRepo.getAllHistory(Instant.now() - Duration.ofDays(7))
        },
        upgradeRepo.upgradeInfo.map { it.isPro },
        analyzerSettings.hintLowSpaceDismissed.flow,
    ) { data, snapshots, isPro, hintDismissed ->
        val snapshotsByStorage = snapshots.groupBy { it.storageId }
        State(
            storages = data.storages.map { storage ->
                Row(
                    storage = storage,
                    snapshots = snapshotsByStorage[storage.id.externalId.toString()]
                        .orEmpty()
                        .sortedBy { it.recordedAt },
                    isPro = isPro,
                )
            },
            showLowSpaceHint = !isPro && !hintDismissed,
        )
    }

    val state: StateFlow<State> = combine(
        storagesState,
        analyzer.progress,
    ) { base, progress ->
        base.copy(progress = progress)
    }.safeStateIn(initialValue = State(), onError = { State() })

    fun refresh() = launch {
        log(TAG) { "refresh()" }
        analyzer.submit(DeviceStorageScanTask())
    }

    fun onStorageClick(row: Row) {
        log(TAG) { "onStorageClick(${row.storage.id})" }
        if (row.storage.setupIncomplete) {
            navTo(SetupRoute())
        } else {
            navTo(StorageContentRoute(storageId = row.storage.id))
        }
    }

    fun onTrendClick(row: Row) {
        log(TAG) { "onTrendClick(${row.storage.id}, isPro=${row.isPro})" }
        if (row.isPro) {
            navTo(SpaceHistoryRoute(storageId = row.storage.id.externalId.toString()))
        } else {
            navTo(UpgradeRoute())
        }
    }

    data class Row(
        val storage: DeviceStorage,
        val snapshots: List<SpaceSnapshotEntity> = emptyList(),
        val isPro: Boolean = false,
    )

    // No re-arm: unlike the scheduler's battery hint there is no condition that can clear and
    // legitimately raise this pitch again.
    fun dismissLowSpaceHint() = launch {
        log(TAG) { "dismissLowSpaceHint()" }
        analyzerSettings.hintLowSpaceDismissed.value(true)
    }

    fun openUpgrade() {
        log(TAG) { "openUpgrade()" }
        navTo(UpgradeRoute())
    }

    fun onHelpClick() {
        webpageTool.open(HELP_URL)
    }

    data class State(
        val storages: List<Row> = emptyList(),
        val progress: Progress.Data? = null,
        val showLowSpaceHint: Boolean = false,
    )

    companion object {
        private val TAG = logTag("Analyzer", "Storage", "ViewModel")
        private const val HELP_URL = "https://sdmse.darken.eu/storageanalyzer"
    }
}
