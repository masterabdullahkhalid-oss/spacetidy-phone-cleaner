package com.kmtech.spacetidy.common.filter

import com.kmtech.spacetidy.common.navigation.NavigationDestination
import kotlinx.serialization.Serializable

@Serializable
data class CustomFilterEditorRoute(
    val initial: CustomFilterEditorOptions? = null,
    val identifier: String? = null,
) : NavigationDestination
