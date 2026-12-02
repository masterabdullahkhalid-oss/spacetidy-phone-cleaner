package com.kmtech.spacetidy.appcontrol.core.restore

import com.kmtech.spacetidy.automation.core.AutomationTask
import com.kmtech.spacetidy.common.pkgs.features.InstallId

class RestoreAutomationTask(
    val targets: List<InstallId>,
) : AutomationTask {

    data class Result(
        val successful: Collection<InstallId>,
        val failed: Map<InstallId, Exception>,
    ) : AutomationTask.Result
}
