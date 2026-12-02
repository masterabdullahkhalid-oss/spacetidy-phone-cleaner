package com.kmtech.spacetidy.stats.ui

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.kmtech.spacetidy.common.navigation.NavigationEntry
import com.kmtech.spacetidy.stats.ui.paths.AffectedPathsScreenHost
import com.kmtech.spacetidy.stats.ui.pkgs.AffectedPkgsScreenHost
import com.kmtech.spacetidy.stats.ui.reports.ReportsScreenHost
import com.kmtech.spacetidy.stats.ui.settings.StatsSettingsScreenHost
import com.kmtech.spacetidy.stats.ui.spacehistory.SpaceHistoryScreenHost
import javax.inject.Inject

class StatsNavigation @Inject constructor() : NavigationEntry {

    override fun EntryProviderScope<NavKey>.setup() {
        entry<StatsSettingsRoute> { StatsSettingsScreenHost() }
        entry<ReportsRoute> { ReportsScreenHost() }
        entry<AffectedPkgsRoute> { route -> AffectedPkgsScreenHost(route = route) }
        entry<AffectedFilesRoute> { route -> AffectedPathsScreenHost(route = route) }
        entry<SpaceHistoryRoute> { route -> SpaceHistoryScreenHost(route = route) }
    }
}
