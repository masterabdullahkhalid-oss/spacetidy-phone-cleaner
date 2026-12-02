package com.kmtech.spacetidy.main.ui.dashboard

import android.content.Intent
import com.kmtech.spacetidy.appcleaner.core.tasks.AppCleanerProcessingTask
import com.kmtech.spacetidy.corpsefinder.core.tasks.CorpseFinderDeleteTask
import com.kmtech.spacetidy.deduplicator.core.Duplicate
import com.kmtech.spacetidy.deduplicator.core.tasks.DeduplicatorDeleteTask
import com.kmtech.spacetidy.main.core.SDMTool
import com.kmtech.spacetidy.systemcleaner.core.tasks.SystemCleanerProcessingTask

sealed interface DashboardEvents {

    data object TodoHint : DashboardEvents
    data object SetupDismissHint : DashboardEvents

    data class CorpseFinderDeleteConfirmation(
        val task: CorpseFinderDeleteTask,
    ) : DashboardEvents

    data class SystemCleanerDeleteConfirmation(
        val task: SystemCleanerProcessingTask,
    ) : DashboardEvents

    data class AppCleanerDeleteConfirmation(
        val task: AppCleanerProcessingTask,
    ) : DashboardEvents

    data class DeduplicatorDeleteConfirmation(
        val task: DeduplicatorDeleteTask,
        val clusters: List<Duplicate.Cluster>? = null,
    ) : DashboardEvents

    data class TaskResult(
        val result: SDMTool.Task.Result
    ) : DashboardEvents

    data class OpenIntent(val intent: Intent) : DashboardEvents

    data object SqueezerSetup : DashboardEvents

    data object ShowShortRecordingWarning : DashboardEvents

    data class ShowUnknownFolders(
        val unknownPaths: List<String>,
        val scannedCount: Int,
        val skippedCount: Int,
    ) : DashboardEvents

}
