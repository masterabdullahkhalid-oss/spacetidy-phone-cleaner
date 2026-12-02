package com.kmtech.spacetidy.common.root

import androidx.annotation.StringRes
import com.kmtech.spacetidy.common.ca.toCaString
import com.kmtech.spacetidy.common.error.HasLocalizedError
import com.kmtech.spacetidy.common.error.LocalizedError

class RootUnavailableException @JvmOverloads constructor(
    message: String? = null,
    cause: Throwable? = null,
    @StringRes val errorMsgRes: Int = com.kmtech.spacetidy.common.R.string.general_error_root_unavailable
) : RootException(message = message, cause = cause), HasLocalizedError {

    override fun getLocalizedError() = LocalizedError(
        throwable = this,
        label = "RootUnavailableException".toCaString(),
        description = errorMsgRes.toCaString()
    )
}