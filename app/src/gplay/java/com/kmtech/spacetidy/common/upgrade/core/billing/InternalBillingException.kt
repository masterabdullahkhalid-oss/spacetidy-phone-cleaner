package com.kmtech.spacetidy.common.upgrade.core.billing

import com.kmtech.spacetidy.R
import com.kmtech.spacetidy.common.ca.toCaString
import com.kmtech.spacetidy.common.error.HasLocalizedError
import com.kmtech.spacetidy.common.error.LocalizedError

class InternalBillingException(cause: Throwable) :
    BillingException("An internal Google Play error occurred.", cause), HasLocalizedError {

    override fun getLocalizedError(): LocalizedError = LocalizedError(
        throwable = this,
        label = R.string.upgrades_gplay_internal_error_title.toCaString(),
        description = R.string.upgrades_gplay_internal_error_description.toCaString(),
    )
}
