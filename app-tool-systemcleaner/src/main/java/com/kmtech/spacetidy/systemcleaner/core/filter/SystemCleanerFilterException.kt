package com.kmtech.spacetidy.systemcleaner.core.filter

import com.kmtech.spacetidy.common.ca.caString
import com.kmtech.spacetidy.common.ca.toCaString
import com.kmtech.spacetidy.common.error.HasLocalizedError
import com.kmtech.spacetidy.common.error.LocalizedError
import com.kmtech.spacetidy.common.error.localized

class SystemCleanerFilterException(
    val filter: SystemCleanerFilter,
    override val cause: Throwable
) : Exception(), HasLocalizedError {

    override val message: String
        get() = "SystemCleaner filter failed: $filter"

    override fun getLocalizedError(): LocalizedError = LocalizedError(
        throwable = this,
        label = com.kmtech.spacetidy.common.R.string.general_error_label.toCaString(),
        description = caString {
            val subReason = cause.localized(it).asText().get(it)
            "SystemCleaner filter failed: $filter.\n\n$subReason"
        }
    )
}