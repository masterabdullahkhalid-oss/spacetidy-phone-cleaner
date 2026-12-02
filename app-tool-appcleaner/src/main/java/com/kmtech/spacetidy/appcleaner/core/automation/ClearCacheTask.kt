package com.kmtech.spacetidy.appcleaner.core.automation

import com.kmtech.spacetidy.automation.core.AutomationTask
import com.kmtech.spacetidy.common.pkgs.features.InstallId

class ClearCacheTask(
    val targets: List<InstallId>,
    val returnToApp: Boolean,
    val isWholeToolClean: Boolean,
    val onSuccess: (InstallId) -> Unit,
    val onError: (InstallId, Exception) -> Unit,
) : AutomationTask {

    data class Result(
        val successful: Collection<InstallId>,
        val failed: Map<InstallId, Exception>,
    ) : AutomationTask.Result
}