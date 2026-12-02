package com.kmtech.spacetidy.automation.core.errors

import com.kmtech.spacetidy.automation.R
import com.kmtech.spacetidy.common.ca.caString
import com.kmtech.spacetidy.common.ca.toCaString
import com.kmtech.spacetidy.common.error.HasLocalizedError
import com.kmtech.spacetidy.common.error.LocalizedError

class AutomationSchedulerException(
    override val cause: Throwable,
) : AutomationException(cause = cause), HasLocalizedError {
    override fun getLocalizedError() = LocalizedError(
        throwable = this,
        label = R.string.automation_error_scheduler_title.toCaString(),
        description = caString {
            val sb = StringBuilder(it.getString(R.string.automation_error_scheduler_body))
            if (cause is HasLocalizedError) {
                sb.append("\n\n")
                sb.append((cause as HasLocalizedError).getLocalizedError().description.get(it))
            }
            sb.toString()
        },
    )
}
