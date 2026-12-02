package com.kmtech.spacetidy.main.core.taskmanager

import com.kmtech.spacetidy.appcleaner.core.tasks.AppCleanerSchedulerTask
import com.kmtech.spacetidy.common.datastore.value
import com.kmtech.spacetidy.corpsefinder.core.tasks.CorpseFinderSchedulerTask
import com.kmtech.spacetidy.main.core.SDMTool
import com.kmtech.spacetidy.scheduler.core.SchedulerSettings
import com.kmtech.spacetidy.systemcleaner.core.tasks.SystemCleanerSchedulerTask
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SchedulerTaskFactoryImpl @Inject constructor(
    private val schedulerSettings: SchedulerSettings,
) : SchedulerTaskFactory {

    override suspend fun createTasks(
        scheduleId: String,
        enabledTools: Set<SDMTool.Type>,
    ): List<SDMTool.Task> = enabledTools.mapNotNull { type ->
        when (type) {
            SDMTool.Type.CORPSEFINDER -> CorpseFinderSchedulerTask(scheduleId)
            SDMTool.Type.SYSTEMCLEANER -> SystemCleanerSchedulerTask(scheduleId)
            SDMTool.Type.APPCLEANER -> {
                val useAutomation = schedulerSettings.useAutomation.value()
                AppCleanerSchedulerTask(scheduleId, useAutomation = useAutomation)
            }
            else -> null
        }
    }
}
