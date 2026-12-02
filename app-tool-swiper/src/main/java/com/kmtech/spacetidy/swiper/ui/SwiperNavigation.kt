package com.kmtech.spacetidy.swiper.ui

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.kmtech.spacetidy.common.navigation.NavigationEntry
import com.kmtech.spacetidy.common.navigation.routes.SwiperSessionsRoute
import com.kmtech.spacetidy.swiper.ui.sessions.SwiperSessionsScreenHost
import com.kmtech.spacetidy.swiper.ui.settings.SwiperSettingsScreenHost
import com.kmtech.spacetidy.swiper.ui.status.SwiperStatusScreenHost
import com.kmtech.spacetidy.swiper.ui.swipe.SwiperSwipeScreenHost
import javax.inject.Inject

class SwiperNavigation @Inject constructor() : NavigationEntry {

    override fun EntryProviderScope<NavKey>.setup() {
        entry<SwiperSettingsRoute> { SwiperSettingsScreenHost() }
        entry<SwiperStatusRoute> { route -> SwiperStatusScreenHost(route = route) }
        entry<SwiperSessionsRoute> { SwiperSessionsScreenHost() }
        entry<SwiperSwipeRoute> { route -> SwiperSwipeScreenHost(route = route) }
    }
}
