package com.kmtech.spacetidy.main.core.taskmanager

import com.kmtech.spacetidy.main.core.SDMTool

fun interface SchedulerTaskFactory {
    suspend fun createTasks(
        scheduleId: String,
        enabledTools: Set<SDMTool.Type>,
    ): List<SDMTool.Task>
}
