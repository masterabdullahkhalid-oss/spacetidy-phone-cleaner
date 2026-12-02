package com.kmtech.spacetidy.automation.core

import android.content.Context
import android.content.Intent

fun interface AutomationReturnHelper {
    fun createReturnToAppIntent(context: Context): Intent
}
