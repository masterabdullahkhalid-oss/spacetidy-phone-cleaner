package com.kmtech.spacetidy.common.ipc

import android.os.DeadObjectException
import com.kmtech.spacetidy.common.R
import com.kmtech.spacetidy.common.ca.caString
import com.kmtech.spacetidy.common.ca.toCaString
import com.kmtech.spacetidy.common.error.HasLocalizedError
import com.kmtech.spacetidy.common.error.LocalizedError
import com.kmtech.spacetidy.common.error.getStackTracePeek

class ServiceConnectionLostException(
    override val cause: DeadObjectException
) : Exception(), HasLocalizedError {

    override fun getLocalizedError(): LocalizedError = LocalizedError(
        throwable = this,
        label = R.string.general_error_ipc_deadobject_title.toCaString(),
        description = caString {
            var message = it.getString(R.string.general_error_ipc_deadobject_description)
            message += "\n\n"
            message += cause.getStackTracePeek()
            message
        }
    )

}