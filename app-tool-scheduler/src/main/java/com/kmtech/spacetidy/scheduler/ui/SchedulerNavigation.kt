package com.kmtech.spacetidy.scheduler.ui

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.kmtech.spacetidy.common.navigation.NavigationEntry
import com.kmtech.spacetidy.common.navigation.modalBottomSheetMetadata
import com.kmtech.spacetidy.scheduler.ui.manager.SchedulerManagerScreenHost
import com.kmtech.spacetidy.scheduler.ui.manager.create.ScheduleItemSheetHost
import com.kmtech.spacetidy.scheduler.ui.settings.SchedulerSettingsScreenHost
import javax.inject.Inject

class SchedulerNavigation @Inject constructor() : NavigationEntry {

    override fun EntryProviderScope<NavKey>.setup() {
        entry<SchedulerSettingsRoute> { SchedulerSettingsScreenHost() }
        entry<SchedulerManagerRoute> { SchedulerManagerScreenHost() }
        entry<ScheduleItemRoute>(metadata = modalBottomSheetMetadata()) { route ->
            ScheduleItemSheetHost(scheduleId = route.scheduleId)
        }
    }
}
