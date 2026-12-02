package com.kmtech.spacetidy.squeezer.ui

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.kmtech.spacetidy.common.navigation.NavigationEntry
import com.kmtech.spacetidy.squeezer.ui.list.SqueezerListScreenHost
import com.kmtech.spacetidy.squeezer.ui.settings.SqueezerSettingsScreenHost
import com.kmtech.spacetidy.squeezer.ui.setup.SqueezerSetupScreenHost
import javax.inject.Inject

class SqueezerNavigation @Inject constructor() : NavigationEntry {

    override fun EntryProviderScope<NavKey>.setup() {
        entry<SqueezerSettingsRoute> { SqueezerSettingsScreenHost() }
        entry<SqueezerSetupRoute> { SqueezerSetupScreenHost() }
        entry<SqueezerListRoute> { SqueezerListScreenHost() }
    }
}
