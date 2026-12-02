package com.kmtech.spacetidy.appcleaner.ui

import com.kmtech.spacetidy.common.navigation.NavigationDestination
import com.kmtech.spacetidy.common.pkgs.features.InstallId
import kotlinx.serialization.Serializable

@Serializable
data object AppCleanerSettingsRoute : NavigationDestination

@Serializable
data object AppCleanerListRoute : NavigationDestination

@Serializable
data class AppJunkDetailsRoute(
    val identifier: InstallId? = null,
) : NavigationDestination
