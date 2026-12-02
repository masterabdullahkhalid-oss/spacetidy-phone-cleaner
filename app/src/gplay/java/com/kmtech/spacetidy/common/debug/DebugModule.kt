package com.kmtech.spacetidy.common.debug

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import com.kmtech.spacetidy.common.debug.autoreport.GooglePlayReporting
import javax.inject.Singleton

@InstallIn(SingletonComponent::class)
@Module
abstract class DebugModule {
    @Binds
    @Singleton
    abstract fun autoreporting(foss: GooglePlayReporting): AutomaticBugReporter
}