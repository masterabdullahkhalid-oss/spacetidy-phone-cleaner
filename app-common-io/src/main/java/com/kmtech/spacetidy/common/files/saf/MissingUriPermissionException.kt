package com.kmtech.spacetidy.common.files.saf

import com.kmtech.spacetidy.common.files.APath
import com.kmtech.spacetidy.common.files.ReadException

class MissingUriPermissionException(
    message: String? = "No matching UriPermission",
    path: APath? = null,
    cause: Throwable? = null,
) : ReadException(message = message, cause = cause, path = path)