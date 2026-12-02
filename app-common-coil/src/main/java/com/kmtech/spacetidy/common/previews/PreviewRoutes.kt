package com.kmtech.spacetidy.common.previews

import com.kmtech.spacetidy.common.navigation.NavigationDestination
import kotlinx.serialization.Serializable

@Serializable
data class PreviewRoute(
    val options: PreviewOptions,
) : NavigationDestination
