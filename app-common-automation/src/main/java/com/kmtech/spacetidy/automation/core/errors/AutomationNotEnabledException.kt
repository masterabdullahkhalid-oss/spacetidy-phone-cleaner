package com.kmtech.spacetidy.automation.core.errors

import com.kmtech.spacetidy.automation.R
import com.kmtech.spacetidy.common.ca.toCaString
import com.kmtech.spacetidy.common.error.HasLocalizedError
import com.kmtech.spacetidy.common.error.LocalizedError

open class AutomationNotEnabledException(
    override val message: String = "Accessibility service is not enabled"
) : AutomationUnavailableException(), HasLocalizedError {

    override fun getLocalizedError(): LocalizedError = LocalizedError(
        throwable = this,
        label = R.string.automation_error_not_enabled_title.toCaString(),
        description = R.string.automation_error_not_enabled_body.toCaString(),
    )

}