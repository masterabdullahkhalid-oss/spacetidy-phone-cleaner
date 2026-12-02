package com.kmtech.spacetidy.automation.core.errors

import android.view.WindowManager
import com.kmtech.spacetidy.automation.R
import com.kmtech.spacetidy.common.ca.toCaString
import com.kmtech.spacetidy.common.error.HasLocalizedError
import com.kmtech.spacetidy.common.error.LocalizedError

open class AutomationOverlayException(
    cause: WindowManager.BadTokenException,
) : AutomationException(
    "Couldn't show overlay. This sometimes happens on certain devices — a reboot usually helps.",
    cause,
), HasLocalizedError {

    override fun getLocalizedError(): LocalizedError = LocalizedError(
        throwable = this,
        label = R.string.automation_error_overlay_title.toCaString(),
        description = R.string.automation_error_overlay_body.toCaString(),
    )

}