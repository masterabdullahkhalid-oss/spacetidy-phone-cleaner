package com.kmtech.spacetidy.scheduler.ui

import com.kmtech.spacetidy.common.navigation.NavigationDestination
import kotlinx.serialization.Serializable

@Serializable
data object SchedulerSettingsRoute : NavigationDestination

@Serializable
data object SchedulerManagerRoute : NavigationDestination

@Serializable
data class ScheduleItemRoute(
    val scheduleId: String,
) : NavigationDestination
