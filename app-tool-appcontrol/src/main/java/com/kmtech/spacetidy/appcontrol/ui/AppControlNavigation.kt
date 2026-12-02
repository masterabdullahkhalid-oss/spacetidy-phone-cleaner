package com.kmtech.spacetidy.appcontrol.ui

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.kmtech.spacetidy.appcontrol.ui.list.AppControlListScreenHost
import com.kmtech.spacetidy.appcontrol.ui.list.actions.AppActionSheetHost
import com.kmtech.spacetidy.appcontrol.ui.settings.AppControlSettingsScreenHost
import com.kmtech.spacetidy.common.navigation.NavigationEntry
import com.kmtech.spacetidy.common.navigation.modalBottomSheetMetadata
import com.kmtech.spacetidy.common.navigation.routes.AppControlListRoute
import javax.inject.Inject

class AppControlNavigation @Inject constructor() : NavigationEntry {

    override fun EntryProviderScope<NavKey>.setup() {
        entry<AppControlSettingsRoute> { AppControlSettingsScreenHost() }
        entry<AppControlListRoute> { AppControlListScreenHost() }
        entry<AppActionRoute>(metadata = modalBottomSheetMetadata()) { route ->
            AppActionSheetHost(installId = route.installId)
        }
    }
}
