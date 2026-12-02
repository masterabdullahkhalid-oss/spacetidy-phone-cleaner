package com.kmtech.spacetidy.screenshots

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.android.tools.screenshot.PreviewTest
import com.kmtech.spacetidy.appcleaner.core.tasks.AppCleanerScanTask
import com.kmtech.spacetidy.common.WebpageTool
import com.kmtech.spacetidy.common.compose.preview.PreviewWrapper
import com.kmtech.spacetidy.corpsefinder.core.tasks.CorpseFinderScanTask
import com.kmtech.spacetidy.deduplicator.core.tasks.DeduplicatorScanTask
import com.kmtech.spacetidy.main.core.SDMTool
import com.kmtech.spacetidy.main.ui.dashboard.BottomBarState
import com.kmtech.spacetidy.main.ui.dashboard.DashboardScreen
import com.kmtech.spacetidy.main.ui.dashboard.DashboardViewModel
import com.kmtech.spacetidy.main.ui.dashboard.HeroSummary
import com.kmtech.spacetidy.main.ui.dashboard.cards.TitleDashboardCardItem
import com.kmtech.spacetidy.main.ui.dashboard.cards.ToolDashboardCardItem
import com.kmtech.spacetidy.systemcleaner.core.tasks.SystemCleanerScanTask

private const val KB = 1024L
private const val MB = 1024L * KB

private fun toolCard(
    type: SDMTool.Type,
    result: SDMTool.Task.Result,
) = ToolDashboardCardItem(
    toolType = type,
    isInitializing = false,
    result = result,
    progress = null,
    showProRequirement = false,
    onScan = {},
    onDelete = {},
    onViewTool = {},
    onViewDetails = {},
    onCancel = {},
    onDismissResult = null,
)

@PreviewTest
@PlayStoreLocales
@Composable
fun DashboardScreenshot() {
    val context = LocalContext.current
    PreviewWrapper {
        DashboardScreen(
            listState = DashboardViewModel.ListState(
                items = listOf(
                    TitleDashboardCardItem(
                        upgradeInfo = null,
                        isWorking = false,
                        onRibbonClicked = {},
                        webpageTool = WebpageTool(context),
                        onMascotTriggered = {},
                    ),
                    toolCard(SDMTool.Type.CORPSEFINDER, CorpseFinderScanTask.Success(itemCount = 12, recoverableSpace = 129 * KB)),
                    toolCard(SDMTool.Type.SYSTEMCLEANER, SystemCleanerScanTask.Success(itemCount = 51, recoverableSpace = 852 * MB)),
                    toolCard(SDMTool.Type.APPCLEANER, AppCleanerScanTask.Success(itemCount = 498, recoverableSpace = 87 * MB)),
                    toolCard(SDMTool.Type.DEDUPLICATOR, DeduplicatorScanTask.Success(itemCount = 60, recoverableSpace = 32 * MB)),
                ),
            ),
            bottomBarState = BottomBarState(
                isReady = true,
                actionState = BottomBarState.Action.DELETE,
                activeTasks = 0,
                queuedTasks = 0,
                heroSummary = HeroSummary(
                    mode = HeroSummary.Mode.FREEABLE,
                    totalSize = 971 * MB,
                    itemCount = 621,
                    tools = listOf(
                        HeroSummary.ToolSlice(SDMTool.Type.CORPSEFINDER, 129 * KB, 12),
                        HeroSummary.ToolSlice(SDMTool.Type.SYSTEMCLEANER, 852 * MB, 51),
                        HeroSummary.ToolSlice(SDMTool.Type.APPCLEANER, 87 * MB, 498),
                        HeroSummary.ToolSlice(SDMTool.Type.DEDUPLICATOR, 32 * MB, 60),
                    ),
                ),
                upgradeInfo = null,
            ),
            // The hero starts collapsed unless a one-tap action expanded it; without this the card
            // would silently vanish from the store screenshot.
            isHeroExpanded = true,
        )
    }
}
