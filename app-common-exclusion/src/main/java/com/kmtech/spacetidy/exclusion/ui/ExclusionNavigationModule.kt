package com.kmtech.spacetidy.exclusion.ui

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import com.kmtech.spacetidy.common.navigation.NavigationEntry

@Module
@InstallIn(SingletonComponent::class)
abstract class ExclusionNavigationModule {

    @Binds
    @IntoSet
    abstract fun exclusionNavigation(entry: ExclusionNavigation): NavigationEntry
}
