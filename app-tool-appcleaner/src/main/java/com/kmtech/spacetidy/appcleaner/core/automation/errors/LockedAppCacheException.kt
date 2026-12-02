package com.kmtech.spacetidy.appcleaner.core.automation.errors

import com.kmtech.spacetidy.appcleaner.R
import com.kmtech.spacetidy.automation.core.errors.PlanAbortException
import com.kmtech.spacetidy.common.ca.toCaString
import com.kmtech.spacetidy.common.error.HasLocalizedError
import com.kmtech.spacetidy.common.error.LocalizedError

class LockedAppCacheException(
    message: String,
) : PlanAbortException(message), HasLocalizedError {
    override fun getLocalizedError() = LocalizedError(
        throwable = this,
        label = R.string.appcleaner_automation_error_locked_appcache_title.toCaString(),
        description = R.string.appcleaner_automation_error_locked_appcache_body.toCaString()
    )
}
