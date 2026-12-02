package com.kmtech.spacetidy.automation.core.debug

import com.kmtech.spacetidy.automation.core.AutomationTask
import java.util.UUID

data class DebugTask(
    val runId: UUID = UUID.randomUUID(),
) : AutomationTask {

    data class Result(val task: DebugTask) : AutomationTask.Result
}