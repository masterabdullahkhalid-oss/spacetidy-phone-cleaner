package com.kmtech.spacetidy.swiper.ui.sessions

import dagger.hilt.android.lifecycle.HiltViewModel
import com.kmtech.spacetidy.common.WebpageTool
import com.kmtech.spacetidy.common.areas.DataArea
import com.kmtech.spacetidy.common.areas.DataAreaManager
import com.kmtech.spacetidy.common.areas.currentAreas
import com.kmtech.spacetidy.common.areas.isSensitiveRoot
import com.kmtech.spacetidy.common.coroutine.DispatcherProvider
import com.kmtech.spacetidy.common.debug.logging.Logging.Priority.INFO
import com.kmtech.spacetidy.common.debug.logging.Logging.Priority.WARN
import com.kmtech.spacetidy.common.debug.logging.log
import com.kmtech.spacetidy.common.debug.logging.logTag
import com.kmtech.spacetidy.common.files.APath
import com.kmtech.spacetidy.common.files.SwiperSessionCreator
import com.kmtech.spacetidy.common.files.matches
import com.kmtech.spacetidy.common.flow.combine
import com.kmtech.spacetidy.common.navigation.NavigationController
import com.kmtech.spacetidy.common.navigation.routes.UpgradeRoute
import com.kmtech.spacetidy.common.picker.PickerRequest
import com.kmtech.spacetidy.common.picker.PickerResultKey
import com.kmtech.spacetidy.common.picker.PickerRoute
import com.kmtech.spacetidy.common.progress.Progress
import com.kmtech.spacetidy.common.uix.ViewModel4
import com.kmtech.spacetidy.common.upgrade.UpgradeRepo
import com.kmtech.spacetidy.main.core.SDMTool
import com.kmtech.spacetidy.main.core.taskmanager.TaskSubmitter
import com.kmtech.spacetidy.swiper.core.FileTypeFilter
import com.kmtech.spacetidy.swiper.core.SortOrder
import com.kmtech.spacetidy.swiper.core.Swiper
import com.kmtech.spacetidy.swiper.core.SwiperSettings
import com.kmtech.spacetidy.swiper.core.tasks.SwiperScanTask
import com.kmtech.spacetidy.swiper.ui.SwiperSwipeRoute
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject

@HiltViewModel
class SwiperSessionsViewModel @Inject constructor(
    dispatcherProvider: DispatcherProvider,
    private val swiper: Swiper,
    private val taskSubmitter: TaskSubmitter,
    private val upgradeRepo: UpgradeRepo,
    private val navCtrl: NavigationController,
    private val dataAreaManager: DataAreaManager,
    private val webpageTool: WebpageTool,
) : ViewModel4(dispatcherProvider, tag = TAG) {

    private val selectedPaths = MutableStateFlow<Set<APath>>(emptySet())
    private val scanningSessionId = MutableStateFlow<String?>(null)
    private val cancellingSessionId = MutableStateFlow<String?>(null)
    private val refreshingSessionId = MutableStateFlow<String?>(null)

    init {
        navCtrl.consumeResults(PickerResultKey(PICKER_REQUEST_KEY))
            .onEach { result ->
                log(TAG, INFO) { "Picker returned ${result.selectedPaths.size} paths" }
                val paths = result.selectedPaths
                selectedPaths.value = paths
                if (paths.isEmpty()) return@onEach
                if (swiper.createSession(paths) is SwiperSessionCreator.Result.LimitReached) {
                    navTo(UpgradeRoute())
                }
            }
            .launchIn(vmScope)
    }

    val state: StateFlow<State> = combine(
        swiper.getSessionsWithStats(),
        swiper.progress,
        selectedPaths,
        upgradeRepo.upgradeInfo,
        scanningSessionId,
        cancellingSessionId,
        refreshingSessionId,
        dataAreaManager.results,
    ) { sessionsWithStats, progress, paths, upgradeInfo,
        scanningId, cancellingId, refreshingId, areaResult ->
        val areas = areaResult.getOrNull()?.areas.orEmpty()
        val riskySessionPaths = sessionsWithStats
            .associate { entry ->
                entry.session.sessionId to entry.session.sourcePaths.filter { p -> p.isSensitiveRootIn(areas) }
            }
            .filterValues { it.isNotEmpty() }
        State(
            sessionsWithStats = sessionsWithStats,
            areSessionsLoaded = true,
            selectedPaths = paths,
            isScanning = progress != null,
            progress = progress,
            // GPlay initially reports non-Pro while its billing handshake is still in flight.
            // Keep that state unknown so the free-tier card is only shown after a real lookup.
            // Settledness rides the same Info emission, so it can't pair with stale ownership.
            isPro = when {
                upgradeInfo.isPro -> true
                upgradeInfo.isSettled -> false
                else -> null
            },
            scanningSessionId = scanningId,
            cancellingSessionId = cancellingId,
            refreshingSessionId = refreshingId,
            riskySessionIds = riskySessionPaths.keys,
            riskySessionPaths = riskySessionPaths,
            areasUnavailable = areaResult.isFailure,
        )
    }.safeStateIn(
        initialValue = State(),
        onError = { State() },
    )

    fun openPicker() {
        log(TAG, INFO) { "openPicker()" }
        navTo(
            PickerRoute(
                request = PickerRequest(
                    requestKey = PICKER_REQUEST_KEY,
                    // Files + folders: lets the user pick loose files and whole subfolders, e.g. select
                    // a folder's contents then deselect a subfolder they don't want to sort.
                    mode = PickerRequest.PickMode.FILES_AND_DIRS,
                    allowedAreas = setOf(
                        DataArea.Type.PORTABLE,
                        DataArea.Type.SDCARD,
                        DataArea.Type.PUBLIC_DATA,
                        DataArea.Type.PUBLIC_MEDIA,
                    ),
                ),
            ),
        )
    }

    suspend fun findSensitiveRoots(paths: Collection<APath>): List<APath> {
        val areas = dataAreaManager.currentAreas()
        return paths.filter { it.isSensitiveRootIn(areas) }
    }

    private fun APath.isSensitiveRootIn(areas: Collection<DataArea>): Boolean =
        areas.any { it.isSensitiveRoot && this.matches(it.path) }

    fun onUpgradeClick() {
        log(TAG, INFO) { "onUpgradeClick()" }
        navTo(UpgradeRoute())
    }

    fun updateSessionFilter(sessionId: String, filter: FileTypeFilter) = launch {
        log(TAG, INFO) { "updateSessionFilter($sessionId, $filter)" }
        swiper.updateSessionFilter(sessionId, filter)
    }

    fun updateSessionSortOrder(sessionId: String, sortOrder: SortOrder) = launch {
        log(TAG, INFO) { "updateSessionSortOrder($sessionId, $sortOrder)" }
        swiper.updateSessionSortOrder(sessionId, sortOrder)
    }

    fun continueSession(sessionId: String) = launch {
        log(TAG, INFO) { "continueSession($sessionId)" }
        if (!swiper.hasSessionLookups(sessionId)) {
            log(TAG) { "Cache miss for $sessionId, refreshing lookups" }
            refreshingSessionId.value = sessionId
            try {
                swiper.refreshSessionLookups(sessionId)
            } finally {
                refreshingSessionId.value = null
            }
        }
        navTo(SwiperSwipeRoute(sessionId = sessionId))
    }

    fun scanSession(sessionId: String) = launch {
        log(TAG, INFO) { "scanSession($sessionId)" }
        // Set before the wait so the row offers Cancel while a data area reload finishes.
        scanningSessionId.value = sessionId
        try {
            if (dataAreaManager.results.first().isFailure) {
                log(TAG, WARN) { "scanSession($sessionId): Data areas are unavailable, not scanning" }
                return@launch
            }
            if (cancellingSessionId.value == sessionId) return@launch
            taskSubmitter.submit(SwiperScanTask(sessionId = sessionId))
        } finally {
            scanningSessionId.value = null
            cancellingSessionId.value = null
        }
    }

    fun cancelScan() {
        log(TAG, INFO) { "cancelScan()" }
        cancellingSessionId.value = scanningSessionId.value
        taskSubmitter.cancel(SDMTool.Type.SWIPER)
    }

    fun discardSession(sessionId: String) = launch {
        log(TAG, INFO) { "discardSession($sessionId)" }
        if (scanningSessionId.value == sessionId) {
            taskSubmitter.cancel(SDMTool.Type.SWIPER)
        }
        swiper.discardSession(sessionId)
    }

    fun renameSession(sessionId: String, label: String?) = launch {
        log(TAG, INFO) { "renameSession($sessionId, $label)" }
        swiper.updateSessionLabel(sessionId, label)
    }

    fun onHelpClick() {
        webpageTool.open(HELP_URL)
    }

    data class State(
        val sessionsWithStats: List<Swiper.SessionWithStats> = emptyList(),
        val areSessionsLoaded: Boolean = false,
        val selectedPaths: Set<APath> = emptySet(),
        val isScanning: Boolean = false,
        val progress: Progress.Data? = null,
        val isPro: Boolean? = null,
        val scanningSessionId: String? = null,
        val cancellingSessionId: String? = null,
        val refreshingSessionId: String? = null,
        val riskySessionIds: Set<String> = emptySet(),
        val riskySessionPaths: Map<String, List<APath>> = emptyMap(),
        /** Without data areas a sensitive root can't be ruled out, so scanning is blocked. */
        val areasUnavailable: Boolean = false,
    ) {
        val canCreateNewSession: Boolean =
            isPro == true || sessionsWithStats.size < SwiperSettings.FREE_VERSION_SESSION_LIMIT
        val freeVersionLimit: Int = SwiperSettings.FREE_VERSION_LIMIT
        val freeSessionLimit: Int = SwiperSettings.FREE_VERSION_SESSION_LIMIT

        fun isSessionScanning(sessionId: String): Boolean = scanningSessionId == sessionId
        fun isSessionCancelling(sessionId: String): Boolean = cancellingSessionId == sessionId
        fun isSessionRefreshing(sessionId: String): Boolean = refreshingSessionId == sessionId
        fun isSessionRisky(sessionId: String): Boolean = sessionId in riskySessionIds
    }

    companion object {
        internal const val PICKER_REQUEST_KEY = "swiper_sessions_picker"
        private val TAG = logTag("Swiper", "Sessions", "ViewModel")
        private const val HELP_URL = "https://sdmse.darken.eu/swiper"
    }
}
