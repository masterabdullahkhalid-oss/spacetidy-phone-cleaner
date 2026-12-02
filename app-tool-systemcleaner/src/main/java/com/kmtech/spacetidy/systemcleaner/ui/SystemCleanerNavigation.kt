package com.kmtech.spacetidy.systemcleaner.ui

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.kmtech.spacetidy.common.filter.CustomFilterEditorRoute
import com.kmtech.spacetidy.common.navigation.NavigationEntry
import com.kmtech.spacetidy.common.navigation.routes.CustomFilterListRoute
import com.kmtech.spacetidy.systemcleaner.ui.customfilter.editor.CustomFilterEditorScreenHost
import com.kmtech.spacetidy.systemcleaner.ui.customfilter.list.CustomFilterListScreenHost
import com.kmtech.spacetidy.systemcleaner.ui.details.FilterContentDetailsScreenHost
import com.kmtech.spacetidy.systemcleaner.ui.list.SystemCleanerListScreenHost
import com.kmtech.spacetidy.systemcleaner.ui.settings.SystemCleanerSettingsScreenHost
import javax.inject.Inject

class SystemCleanerNavigation @Inject constructor() : NavigationEntry {

    override fun EntryProviderScope<NavKey>.setup() {
        entry<SystemCleanerSettingsRoute> { SystemCleanerSettingsScreenHost() }
        entry<CustomFilterListRoute> { CustomFilterListScreenHost() }
        entry<SystemCleanerListRoute> { SystemCleanerListScreenHost() }
        entry<FilterContentDetailsRoute> { route -> FilterContentDetailsScreenHost(route = route) }
        entry<CustomFilterEditorRoute> { route -> CustomFilterEditorScreenHost(route = route) }
    }
}
