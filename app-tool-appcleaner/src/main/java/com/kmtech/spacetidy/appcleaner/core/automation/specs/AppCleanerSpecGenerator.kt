package com.kmtech.spacetidy.appcleaner.core.automation.specs

import com.kmtech.spacetidy.automation.core.specs.AutomationSpec
import com.kmtech.spacetidy.automation.core.specs.SpecGenerator
import com.kmtech.spacetidy.common.pkgs.features.Installed

interface AppCleanerSpecGenerator : SpecGenerator {

    suspend fun getClearCache(pkg: Installed): AutomationSpec
}