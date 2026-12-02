package com.kmtech.spacetidy.automation.core.errors

import com.kmtech.spacetidy.automation.R
import com.kmtech.spacetidy.common.ca.toCaString
import com.kmtech.spacetidy.common.error.HasLocalizedError
import com.kmtech.spacetidy.common.error.LocalizedError

class NoSettingsWindowException(
    message: String,
) : PlanAbortException(message), HasLocalizedError {
    override fun getLocalizedError() = LocalizedError(
        throwable = this,
        label = R.string.automation_error_no_settings_title.toCaString(),
        description = R.string.automation_error_no_settings_body.toCaString()
    )
}
