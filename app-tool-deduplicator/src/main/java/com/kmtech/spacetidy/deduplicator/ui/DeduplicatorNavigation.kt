package com.kmtech.spacetidy.deduplicator.ui

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.kmtech.spacetidy.common.navigation.NavigationEntry
import com.kmtech.spacetidy.deduplicator.ui.details.DeduplicatorDetailsScreenHost
import com.kmtech.spacetidy.deduplicator.ui.list.DeduplicatorListScreenHost
import com.kmtech.spacetidy.deduplicator.ui.settings.DeduplicatorSettingsScreenHost
import com.kmtech.spacetidy.deduplicator.ui.settings.arbiter.ArbiterConfigScreenHost
import javax.inject.Inject

class DeduplicatorNavigation @Inject constructor() : NavigationEntry {

    override fun EntryProviderScope<NavKey>.setup() {
        entry<DeduplicatorSettingsRoute> { DeduplicatorSettingsScreenHost() }
        entry<ArbiterConfigRoute> { ArbiterConfigScreenHost() }
        entry<DeduplicatorListRoute> { DeduplicatorListScreenHost() }
        entry<DeduplicatorDetailsRoute> { route -> DeduplicatorDetailsScreenHost(route = route) }
    }
}
