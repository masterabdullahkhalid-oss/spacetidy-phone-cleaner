package com.kmtech.spacetidy.appcontrol.core.restore

import com.kmtech.spacetidy.appcontrol.R
import com.kmtech.spacetidy.automation.core.errors.PlanAbortException
import com.kmtech.spacetidy.common.ca.toCaString
import com.kmtech.spacetidy.common.error.HasLocalizedError
import com.kmtech.spacetidy.common.error.LocalizedError

/**
 * The system settings show the Restore button for this app, but disabled.
 */
class RestoreUnavailableException(
    message: String,
) : PlanAbortException(message), HasLocalizedError {
    override fun getLocalizedError() = LocalizedError(
        throwable = this,
        label = R.string.appcontrol_restore_unavailable_title.toCaString(),
        description = R.string.appcontrol_restore_unavailable_body.toCaString(),
    )
}
