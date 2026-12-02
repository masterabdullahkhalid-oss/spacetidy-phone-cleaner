package com.kmtech.spacetidy.appcleaner.core.automation.specs.hyperos

import android.content.Intent
import android.provider.Settings
import com.kmtech.spacetidy.appcleaner.R
import com.kmtech.spacetidy.automation.core.errors.InvalidSystemStateException
import com.kmtech.spacetidy.common.WebpageTool
import com.kmtech.spacetidy.common.ca.toCaString
import com.kmtech.spacetidy.common.debug.logging.Logging.Priority.ERROR
import com.kmtech.spacetidy.common.debug.logging.asLog
import com.kmtech.spacetidy.common.debug.logging.log
import com.kmtech.spacetidy.common.debug.logging.logTag
import com.kmtech.spacetidy.common.error.HasLocalizedError
import com.kmtech.spacetidy.common.error.LocalizedError

class SecurityCenterMissingPermissionException(
    message: String = "App `com.miui.securitycenter` is missing the GET_USAGE_STATS permission."
) : InvalidSystemStateException(message), HasLocalizedError {
    override fun getLocalizedError() = LocalizedError(
        throwable = this,
        label = R.string.appcleaner_automation_error_securitycenter_permission_title.toCaString(),
        description = R.string.appcleaner_automation_error_securitycenter_permission_body.toCaString(),
        fixActionLabel = com.kmtech.spacetidy.common.R.string.general_grant_access_action.toCaString(),
        fixAction = {
            try {
                it.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
            } catch (e: Exception) {
                log(TAG, ERROR) { "Failed to open usage access settings: ${e.asLog()}" }
            }
        },
        infoActionLabel = com.kmtech.spacetidy.common.R.string.general_help_action.toCaString(),
        infoAction = { WebpageTool.open(it, "https://sdmse.darken.eu/appcleaner#commiuisecuritycenter") }
    )

    companion object {
        private val TAG = logTag("AppCleaner", "Automation", "HyperOS", "SecurityCenter")
    }
}
