package com.kmtech.spacetidy.common.previews

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.kmtech.spacetidy.common.navigation.NavigationEntry
import javax.inject.Inject

class PreviewNavigation @Inject constructor() : NavigationEntry {

    override fun EntryProviderScope<NavKey>.setup() {
        entry<PreviewRoute> { route -> PreviewScreenHost(route = route) }
    }
}
