package com.kmtech.spacetidy.squeezer.ui

import com.kmtech.spacetidy.common.navigation.NavigationDestination
import kotlinx.serialization.Serializable

@Serializable
data object SqueezerSetupRoute : NavigationDestination

@Serializable
data object SqueezerListRoute : NavigationDestination

@Serializable
data object SqueezerSettingsRoute : NavigationDestination
