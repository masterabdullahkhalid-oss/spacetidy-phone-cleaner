package com.kmtech.spacetidy.main.core.taskmanager

import com.kmtech.spacetidy.R
import com.kmtech.spacetidy.common.ca.toCaString
import com.kmtech.spacetidy.common.error.HasLocalizedError
import com.kmtech.spacetidy.common.error.LocalizedError
import com.kmtech.spacetidy.main.core.SDMTool
import kotlin.time.Duration

class TaskTimeoutException(
    val toolType: SDMTool.Type,
    val timeout: Duration,
) : Exception("Task for $toolType timed out after $timeout"), HasLocalizedError {

    override fun getLocalizedError() = LocalizedError(
        throwable = this,
        label = R.string.tasks_timeout_error_label.toCaString(),
        description = R.string.tasks_timeout_error_desc.toCaString(),
    )
}
