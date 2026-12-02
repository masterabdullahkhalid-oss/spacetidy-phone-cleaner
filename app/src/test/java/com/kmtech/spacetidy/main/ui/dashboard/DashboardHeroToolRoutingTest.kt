package com.kmtech.spacetidy.main.ui.dashboard

import com.kmtech.spacetidy.analyzer.core.Analyzer
import com.kmtech.spacetidy.analyzer.core.AnalyzerSettings
import com.kmtech.spacetidy.appcleaner.core.AppCleaner
import com.kmtech.spacetidy.appcontrol.core.AppControl
import com.kmtech.spacetidy.common.WebpageTool
import com.kmtech.spacetidy.common.areas.DataAreaManager
import com.kmtech.spacetidy.common.datastore.DataStoreValue
import com.kmtech.spacetidy.common.debug.DebugCardProvider
import com.kmtech.spacetidy.common.debug.recorder.core.DebugLogSessionManager
import com.kmtech.spacetidy.common.navigation.NavEvent
import com.kmtech.spacetidy.common.review.ReviewTool
import com.kmtech.spacetidy.common.updater.UpdateService
import com.kmtech.spacetidy.common.upgrade.UpgradeRepo
import com.kmtech.spacetidy.corpsefinder.core.CorpseFinder
import com.kmtech.spacetidy.corpsefinder.ui.CorpseFinderListRoute
import com.kmtech.spacetidy.deduplicator.core.Deduplicator
import com.kmtech.spacetidy.main.core.CurriculumVitae
import com.kmtech.spacetidy.main.core.GeneralSettings
import com.kmtech.spacetidy.main.core.SDMTool
import com.kmtech.spacetidy.main.core.motd.MotdRepo
import com.kmtech.spacetidy.main.core.release.ReleaseManager
import com.kmtech.spacetidy.main.core.taskmanager.TaskManager
import com.kmtech.spacetidy.main.core.taskmanager.TaskSubmitter
import com.kmtech.spacetidy.scheduler.core.SchedulerManager
import com.kmtech.spacetidy.setup.SetupManager
import com.kmtech.spacetidy.squeezer.core.Squeezer
import com.kmtech.spacetidy.stats.core.Report
import com.kmtech.spacetidy.stats.core.SpaceHistoryRepo
import com.kmtech.spacetidy.stats.core.SpaceTracker
import com.kmtech.spacetidy.stats.core.StatsRepo
import com.kmtech.spacetidy.stats.core.StatsSettings
import com.kmtech.spacetidy.stats.ui.AffectedFilesRoute
import com.kmtech.spacetidy.stats.ui.ReportsRoute
import com.kmtech.spacetidy.swiper.core.Swiper
import com.kmtech.spacetidy.systemcleaner.core.SystemCleaner
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import org.junit.jupiter.api.Test
import testhelpers.BaseTest
import testhelpers.coroutine.TestDispatcherProvider
import testhelpers.coroutine.runTest2
import java.time.Instant
import java.util.UUID

/**
 * Routing of the dashboard freed-hero per-tool chips: a "will be freed" chip opens the live list, a
 * "freed" chip opens that tool's report (or the reports list when no report is resolvable).
 */
internal class DashboardHeroToolRoutingTest : BaseTest() {

    private fun TestScope.harness(statsRepo: StatsRepo): DashboardViewModel {
        val taskManager = mockk<TaskManager>(relaxed = true).apply {
            every { state } returns MutableStateFlow(TaskSubmitter.State())
        }
        val corpseFinder = mockk<CorpseFinder>(relaxed = true).apply { every { state } returns emptyFlow() }
        val systemCleaner = mockk<SystemCleaner>(relaxed = true).apply { every { state } returns emptyFlow() }
        val appCleaner = mockk<AppCleaner>(relaxed = true).apply { every { state } returns emptyFlow() }
        val deduplicator = mockk<Deduplicator>(relaxed = true).apply { every { state } returns emptyFlow() }
        val squeezer = mockk<Squeezer>(relaxed = true).apply { every { state } returns emptyFlow() }
        val appControl = mockk<AppControl>(relaxed = true).apply { every { state } returns emptyFlow() }
        val analyzer = mockk<Analyzer>(relaxed = true).apply {
            every { data } returns emptyFlow()
            every { progress } returns emptyFlow()
        }
        // A relaxed mock's flow never emits, which would stall the Analyzer card's combine.
        val analyzerSettings = mockk<AnalyzerSettings>(relaxed = true).apply {
            every { lowStorageThresholdBytes } returns mockk(relaxed = true) {
                every { flow } returns flowOf<Long?>(null)
            }
        }
        val schedulerManager = mockk<SchedulerManager>(relaxed = true).apply { every { state } returns emptyFlow() }
        val setupManager = mockk<SetupManager>(relaxed = true).apply { every { state } returns emptyFlow() }
        val areaManager = mockk<DataAreaManager>(relaxed = true).apply { every { latestResult } returns emptyFlow() }
        val sessionManager = mockk<DebugLogSessionManager>(relaxed = true).apply { every { sessions } returns emptyFlow() }
        val motdRepo = mockk<MotdRepo>(relaxed = true).apply { every { motd } returns emptyFlow() }
        val reviewTool = mockk<ReviewTool>(relaxed = true).apply { every { state } returns emptyFlow() }
        val anniversaryProvider = mockk<AnniversaryProvider>(relaxed = true).apply { every { item } returns emptyFlow() }
        val swiper = mockk<Swiper>(relaxed = true).apply {
            every { getSessionsWithStats() } returns emptyFlow()
            every { progress } returns emptyFlow()
        }
        val upgradeRepo = mockk<UpgradeRepo>(relaxed = true).apply {
            every { upgradeInfo } returns emptyFlow()
        }
        val updateService = mockk<UpdateService>(relaxed = true).apply { every { availableUpdate } returns emptyFlow() }
        val debugCardProvider = mockk<DebugCardProvider>(relaxed = true).apply {
            every { create(any(), any(), any(), any()) } returns emptyFlow()
        }
        val statsSettings = mockk<StatsSettings>(relaxed = true).apply {
            every { retentionReports } returns mockDuration()
            every { retentionPaths } returns mockDuration()
            every { retentionSnapshots } returns mockDuration()
        }
        val generalSettings = mockk<GeneralSettings>(relaxed = true).apply {
            every { dashboardCardConfig } returns mockk(relaxed = true) {
                every { flow } returns emptyFlow()
            }
            // Only CorpseFinder participates in mainAction so cleanup stamping can run without
            // the Pro-gated branches needing live upgrade state.
            every { oneClickCorpseFinderEnabled } returns mockBool(true)
            every { oneClickSystemCleanerEnabled } returns mockBool(false)
            every { oneClickAppCleanerEnabled } returns mockBool(false)
            every { oneClickDeduplicatorEnabled } returns mockBool(false)
        }
        val spaceHistoryRepo = mockk<SpaceHistoryRepo>(relaxed = true).apply {
            every { getAllHistory(any()) } returns emptyFlow()
        }
        val curriculumVitae = mockk<CurriculumVitae>(relaxed = true).apply {
            every { installedAt } returns emptyFlow()
        }

        return DashboardViewModel(
            context = mockk(relaxed = true),
            dispatcherProvider = TestDispatcherProvider(),
            areaManager = areaManager,
            taskManager = taskManager,
            setupManager = setupManager,
            corpseFinder = corpseFinder,
            systemCleaner = systemCleaner,
            appCleaner = appCleaner,
            appControl = appControl,
            analyzer = analyzer,
            analyzerSettings = analyzerSettings,
            debugCardProvider = debugCardProvider,
            deduplicator = deduplicator,
            squeezer = squeezer,
            swiper = swiper,
            upgradeRepo = upgradeRepo,
            generalSettings = generalSettings,
            webpageTool = mockk<WebpageTool>(relaxed = true),
            schedulerManager = schedulerManager,
            updateService = updateService,
            sessionManager = sessionManager,
            motdRepo = motdRepo,
            releaseManager = mockk<ReleaseManager>(relaxed = true),
            reviewTool = reviewTool,
            anniversaryProvider = anniversaryProvider,
            statsRepo = statsRepo,
            statsSettings = statsSettings,
            curriculumVitae = curriculumVitae,
            spaceHistoryRepo = spaceHistoryRepo,
            spaceTracker = mockk<SpaceTracker>(relaxed = true),
            deviceDetective = mockk(relaxed = true),
        )
    }

    private fun mockDuration(): DataStoreValue<java.time.Duration> = mockk(relaxed = true) {
        every { flow } returns MutableStateFlow(java.time.Duration.ZERO)
    }

    private fun mockBool(value: Boolean): DataStoreValue<Boolean> = mockk(relaxed = true) {
        every { flow } returns MutableStateFlow(value)
    }

    private class CollectedNav(val list: MutableList<NavEvent>, private val job: Job) {
        fun cancel() = job.cancel()
    }

    private fun CoroutineScope.collectNav(vm: DashboardViewModel): CollectedNav {
        val list = mutableListOf<NavEvent>()
        val job = launch(start = CoroutineStart.UNDISPATCHED) { vm.navEvents.collect { list.add(it) } }
        return CollectedNav(list, job)
    }

    @Test
    fun `freeable chip opens the live tool list`() = runTest2 {
        val statsRepo = mockk<StatsRepo>(relaxed = true).apply { every { state } returns emptyFlow() }
        val vm = harness(statsRepo)
        val nav = collectNav(vm)

        vm.onHeroToolClick(HeroSummary.Mode.FREEABLE, SDMTool.Type.CORPSEFINDER)
        advanceUntilIdle()

        nav.list shouldBe listOf(NavEvent.GoTo(CorpseFinderListRoute))
        nav.cancel()
    }

    @Test
    fun `freed chip opens that tool's report when one exists`() = runTest2 {
        val id = UUID.randomUUID()
        val report = mockk<Report>(relaxed = true)
        every { report.status } returns Report.Status.SUCCESS
        every { report.reportId } returns id
        val statsRepo = mockk<StatsRepo>(relaxed = true).apply {
            every { state } returns emptyFlow()
            coEvery { getReportForToolSince(SDMTool.Type.CORPSEFINDER, any()) } returns report
        }
        val vm = harness(statsRepo)
        val nav = collectNav(vm)

        vm.onHeroToolClick(HeroSummary.Mode.FREED, SDMTool.Type.CORPSEFINDER)
        advanceUntilIdle()

        nav.list shouldBe listOf<NavEvent>(NavEvent.GoTo(AffectedFilesRoute(id)))
        nav.cancel()
    }

    @Test
    fun `freed chip falls back to the reports list when no report is resolved`() = runTest2 {
        val statsRepo = mockk<StatsRepo>(relaxed = true).apply {
            every { state } returns emptyFlow()
            coEvery { getReportForToolSince(any(), any()) } returns null
        }
        val vm = harness(statsRepo)
        val nav = collectNav(vm)

        vm.onHeroToolClick(HeroSummary.Mode.FREED, SDMTool.Type.SYSTEMCLEANER)
        advanceUntilIdle()

        nav.list shouldBe listOf<NavEvent>(NavEvent.GoTo(ReportsRoute))
        nav.cancel()
    }

    @Test
    fun `freed chip resolves the report against this cleanup's start time`() = runTest2 {
        val sinceSlot = slot<Instant>()
        val statsRepo = mockk<StatsRepo>(relaxed = true).apply {
            every { state } returns emptyFlow()
            coEvery { getReportForToolSince(any(), capture(sinceSlot)) } returns null
        }
        val vm = harness(statsRepo)
        val nav = collectNav(vm)

        val beforeCleanup = Instant.now()
        vm.mainAction(BottomBarState.Action.ONECLICK)
        advanceUntilIdle()

        vm.onHeroToolClick(HeroSummary.Mode.FREED, SDMTool.Type.CORPSEFINDER)
        advanceUntilIdle()

        // The lookup must use this cleanup's batch start, not EPOCH or a stale earlier stamp.
        (sinceSlot.captured >= beforeCleanup) shouldBe true
        nav.list shouldBe listOf<NavEvent>(NavEvent.GoTo(ReportsRoute))
        nav.cancel()
    }

    @Test
    fun `freed chip falls back to the reports list when the latest report failed`() = runTest2 {
        val report = mockk<Report>(relaxed = true)
        every { report.status } returns Report.Status.FAILURE
        val statsRepo = mockk<StatsRepo>(relaxed = true).apply {
            every { state } returns emptyFlow()
            coEvery { getReportForToolSince(any(), any()) } returns report
        }
        val vm = harness(statsRepo)
        val nav = collectNav(vm)

        vm.onHeroToolClick(HeroSummary.Mode.FREED, SDMTool.Type.CORPSEFINDER)
        advanceUntilIdle()

        nav.list shouldBe listOf<NavEvent>(NavEvent.GoTo(ReportsRoute))
        nav.cancel()
    }
}
