package com.kmtech.spacetidy.main.core

import android.content.Intent
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import com.kmtech.spacetidy.automation.core.AutomationReturnHelper
import com.kmtech.spacetidy.main.ui.MainActivity
import javax.inject.Singleton

@InstallIn(SingletonComponent::class)
@Module
class AutomationReturnModule {
    @Provides
    @Singleton
    fun provideAutomationReturnHelper(): AutomationReturnHelper = AutomationReturnHelper { context ->
        Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP or
                    Intent.FLAG_ACTIVITY_NO_ANIMATION
        }
    }
}
