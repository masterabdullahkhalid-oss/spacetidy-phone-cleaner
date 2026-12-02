package com.kmtech.spacetidy.appcontrol.ui

import com.kmtech.spacetidy.common.navigation.NavigationDestination
import com.kmtech.spacetidy.common.pkgs.features.InstallId
import kotlinx.serialization.Serializable

@Serializable
data object AppControlSettingsRoute : NavigationDestination

@Serializable
data class AppActionRoute(
    val installId: InstallId,
) : NavigationDestination
