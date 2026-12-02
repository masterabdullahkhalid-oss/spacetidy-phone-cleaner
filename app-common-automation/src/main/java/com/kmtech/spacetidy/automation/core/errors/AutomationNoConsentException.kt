package com.kmtech.spacetidy.automation.core.errors

import com.kmtech.spacetidy.automation.R
import com.kmtech.spacetidy.common.ca.toCaString
import com.kmtech.spacetidy.common.error.HasLocalizedError
import com.kmtech.spacetidy.common.error.LocalizedError
import com.kmtech.spacetidy.setup.SetupModule
import com.kmtech.spacetidy.setup.SetupRoute
import com.kmtech.spacetidy.setup.SetupScreenOptions

open class AutomationNoConsentException(
    override val message: String = "User has not consented to accessibility service being used",
) : AutomationUnavailableException(), HasLocalizedError {

    override fun getLocalizedError(): LocalizedError = LocalizedError(
        throwable = this,
        label = R.string.automation_error_no_consent_title.toCaString(),
        description = R.string.automation_error_no_consent_body.toCaString(),
        fixActionLabel = com.kmtech.spacetidy.common.R.string.setup_title.toCaString(),
        fixActionRoute = SetupRoute(
            options = SetupScreenOptions(
                showCompleted = true,
                typeFilter = setOf(SetupModule.Type.AUTOMATION),
            ),
        ),
    )
}
