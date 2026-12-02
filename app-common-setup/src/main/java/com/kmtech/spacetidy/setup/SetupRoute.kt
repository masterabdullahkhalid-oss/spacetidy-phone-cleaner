package com.kmtech.spacetidy.setup

import com.kmtech.spacetidy.common.navigation.NavigationDestination
import kotlinx.serialization.Serializable

@Serializable
data class SetupRoute(
    val options: SetupScreenOptions? = null,
) : NavigationDestination
