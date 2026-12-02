package com.kmtech.spacetidy.common.picker

import com.kmtech.spacetidy.common.navigation.NavigationDestination
import kotlinx.serialization.Serializable

@Serializable
data class PickerRoute(
    val request: PickerRequest,
) : NavigationDestination
