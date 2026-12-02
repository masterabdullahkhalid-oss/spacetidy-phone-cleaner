package com.kmtech.spacetidy.common.navigation

import com.kmtech.spacetidy.common.flow.SingleEventFlow

interface NavigationEventSource {
    val navEvents: SingleEventFlow<NavEvent>
}
