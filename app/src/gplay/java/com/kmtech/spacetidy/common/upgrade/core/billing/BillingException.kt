package com.kmtech.spacetidy.common.upgrade.core.billing

import com.kmtech.spacetidy.R
import com.kmtech.spacetidy.common.ca.toCaString
import com.kmtech.spacetidy.common.error.HasLocalizedError
import com.kmtech.spacetidy.common.error.LocalizedError

open class BillingException(
    override val message: String? = null,
    override val cause: Throwable? = null,
) : Exception(), HasLocalizedError {

    override fun getLocalizedError(): LocalizedError = LocalizedError(
        throwable = this,
        label = R.string.upgrades_gplay_billing_error_label.toCaString(),
        description = R.string.upgrades_gplay_billing_error_description.toCaString(message)
    )
}