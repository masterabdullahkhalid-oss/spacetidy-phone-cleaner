package com.kmtech.spacetidy.appcontrol.core.automation.specs

import com.kmtech.spacetidy.automation.core.specs.AutomationSpec
import com.kmtech.spacetidy.automation.core.specs.SpecGenerator
import com.kmtech.spacetidy.common.pkgs.features.Installed

interface AppControlSpecGenerator : SpecGenerator {
    suspend fun getForceStop(pkg: Installed): AutomationSpec
    suspend fun getArchive(pkg: Installed): AutomationSpec
    suspend fun getRestore(pkg: Installed): AutomationSpec
}