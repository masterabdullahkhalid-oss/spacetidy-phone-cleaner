package com.kmtech.spacetidy.appcontrol.core.archive

import com.kmtech.spacetidy.automation.core.AutomationTask
import com.kmtech.spacetidy.common.pkgs.features.InstallId

class ArchiveAutomationTask(
    val targets: List<InstallId>,
) : AutomationTask {

    data class Result(
        val successful: Collection<InstallId>,
        val failed: Map<InstallId, Exception>,
    ) : AutomationTask.Result
}
