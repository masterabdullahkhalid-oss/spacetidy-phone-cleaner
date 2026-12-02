package com.kmtech.spacetidy.systemcleaner.ui

import com.kmtech.spacetidy.common.navigation.NavigationDestination
import kotlinx.serialization.Serializable

@Serializable
data object SystemCleanerSettingsRoute : NavigationDestination

@Serializable
data object SystemCleanerListRoute : NavigationDestination

@Serializable
data class FilterContentDetailsRoute(
    val filterIdentifier: String? = null,
) : NavigationDestination
