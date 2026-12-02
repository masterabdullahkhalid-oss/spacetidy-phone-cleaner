package com.kmtech.spacetidy.appcleaner.ui

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.kmtech.spacetidy.appcleaner.ui.details.AppJunkDetailsScreenHost
import com.kmtech.spacetidy.appcleaner.ui.list.AppCleanerListScreenHost
import com.kmtech.spacetidy.appcleaner.ui.settings.AppCleanerSettingsScreenHost
import com.kmtech.spacetidy.common.navigation.NavigationEntry
import javax.inject.Inject

class AppCleanerNavigation @Inject constructor() : NavigationEntry {

    override fun EntryProviderScope<NavKey>.setup() {
        entry<AppCleanerSettingsRoute> { AppCleanerSettingsScreenHost() }
        entry<AppCleanerListRoute> { AppCleanerListScreenHost() }
        entry<AppJunkDetailsRoute> { route -> AppJunkDetailsScreenHost(route = route) }
    }
}
