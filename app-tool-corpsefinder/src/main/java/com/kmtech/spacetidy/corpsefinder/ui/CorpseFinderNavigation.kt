package com.kmtech.spacetidy.corpsefinder.ui

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.kmtech.spacetidy.common.navigation.NavigationEntry
import com.kmtech.spacetidy.corpsefinder.ui.details.CorpseDetailsScreenHost
import com.kmtech.spacetidy.corpsefinder.ui.list.CorpseFinderListScreenHost
import com.kmtech.spacetidy.corpsefinder.ui.settings.CorpseFinderSettingsScreenHost
import javax.inject.Inject

class CorpseFinderNavigation @Inject constructor() : NavigationEntry {

    override fun EntryProviderScope<NavKey>.setup() {
        entry<CorpseFinderSettingsRoute> { CorpseFinderSettingsScreenHost() }
        entry<CorpseFinderListRoute> { CorpseFinderListScreenHost() }
        entry<CorpseDetailsRoute> { route -> CorpseDetailsScreenHost(route = route) }
    }
}
