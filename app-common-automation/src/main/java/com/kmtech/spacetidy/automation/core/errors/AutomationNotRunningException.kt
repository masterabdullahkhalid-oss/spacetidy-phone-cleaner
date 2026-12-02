package com.kmtech.spacetidy.automation.core.errors

import com.kmtech.spacetidy.automation.R
import com.kmtech.spacetidy.common.ca.toCaString
import com.kmtech.spacetidy.common.error.HasLocalizedError
import com.kmtech.spacetidy.common.error.LocalizedError

open class AutomationNotRunningException(
    override val message: String = "Accessibility service isn't running"
) : AutomationUnavailableException(), HasLocalizedError {
    override fun getLocalizedError(): LocalizedError = LocalizedError(
        throwable = this,
        label = R.string.automation_error_not_running_title.toCaString(),
        description = R.string.automation_error_not_running_body.toCaString(),
    )
}