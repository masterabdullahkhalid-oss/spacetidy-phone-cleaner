package com.kmtech.spacetidy.stats.ui

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import com.kmtech.spacetidy.common.navigation.NavigationEntry

@Module
@InstallIn(SingletonComponent::class)
abstract class StatsNavigationModule {

    @Binds
    @IntoSet
    abstract fun statsNavigation(entry: StatsNavigation): NavigationEntry
}
