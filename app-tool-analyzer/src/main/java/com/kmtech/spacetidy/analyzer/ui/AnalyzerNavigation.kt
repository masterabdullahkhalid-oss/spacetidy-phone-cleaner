package com.kmtech.spacetidy.analyzer.ui

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.kmtech.spacetidy.analyzer.ui.settings.AnalyzerSettingsScreenHost
import com.kmtech.spacetidy.analyzer.ui.storage.app.AppDetailsScreenHost
import com.kmtech.spacetidy.analyzer.ui.storage.apps.AppsScreenHost
import com.kmtech.spacetidy.analyzer.ui.storage.content.ContentScreenHost
import com.kmtech.spacetidy.analyzer.ui.storage.device.DeviceStorageScreenHost
import com.kmtech.spacetidy.analyzer.ui.storage.storage.StorageContentScreenHost
import com.kmtech.spacetidy.common.navigation.NavigationEntry
import com.kmtech.spacetidy.common.navigation.routes.DeviceStorageRoute
import javax.inject.Inject

class AnalyzerNavigation @Inject constructor() : NavigationEntry {

    override fun EntryProviderScope<NavKey>.setup() {
        entry<AnalyzerSettingsRoute> { AnalyzerSettingsScreenHost() }
        entry<DeviceStorageRoute> { DeviceStorageScreenHost() }
        entry<StorageContentRoute> { route -> StorageContentScreenHost(route = route) }
        entry<AppsRoute> { route -> AppsScreenHost(route = route) }
        entry<AppDetailsRoute> { route -> AppDetailsScreenHost(route = route) }
        entry<ContentRoute> { route -> ContentScreenHost(route = route) }
    }
}
