package com.kmtech.spacetidy.appcontrol.core.archive

import com.kmtech.spacetidy.appcontrol.R
import com.kmtech.spacetidy.automation.core.errors.PlanAbortException
import com.kmtech.spacetidy.common.ca.toCaString
import com.kmtech.spacetidy.common.error.HasLocalizedError
import com.kmtech.spacetidy.common.error.LocalizedError

/**
 * The system settings show the Archive button for this app, but disabled.
 */
class ArchiveUnavailableException(
    message: String,
) : PlanAbortException(message), HasLocalizedError {
    override fun getLocalizedError() = LocalizedError(
        throwable = this,
        label = R.string.appcontrol_archive_unavailable_title.toCaString(),
        description = R.string.appcontrol_archive_unavailable_body.toCaString(),
    )
}
