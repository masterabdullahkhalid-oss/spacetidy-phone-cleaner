package com.kmtech.spacetidy.scheduler.core

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import com.kmtech.spacetidy.common.datastore.createValue
import com.kmtech.spacetidy.common.debug.logging.logTag
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SchedulerSettings @Inject constructor(
    @ApplicationContext private val context: Context,
) {

    private val Context.dataStore by preferencesDataStore(name = "settings_scheduler")

    val dataStore: DataStore<Preferences>
        get() = context.dataStore

    val skipWhenPowerSaving = dataStore.createValue("requirement.notpowersaving.enabled", true)
    val skipWhenNotCharging = dataStore.createValue("requirement.charging.enabled", false)
    val useAutomation = dataStore.createValue("option.automation.enabled", false)

    val createdDefaultEntry = dataStore.createValue("default.entry.created", false)

    val hintBatteryDismissed = dataStore.createValue("hint.battery.optimization.dismissed", false)
    val hintAcsScreenLockedDismissed = dataStore.createValue("hint.acs.screenlocked.dismissed", false)

    companion object {
        internal val TAG = logTag("Scheduler", "Settings")
    }
}