package com.kmtech.spacetidy.analyzer.ui

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import com.kmtech.spacetidy.common.navigation.NavigationEntry

@Module
@InstallIn(SingletonComponent::class)
abstract class AnalyzerNavigationModule {

    @Binds
    @IntoSet
    abstract fun analyzerNavigation(entry: AnalyzerNavigation): NavigationEntry
}
