package com.kmtech.spacetidy.appcontrol.core.uninstall

import com.kmtech.spacetidy.common.pkgs.features.InstallId
import okio.IOException

open class UninstallException @JvmOverloads constructor(
    message: String? = null,
    installId: InstallId? = null,
    cause: Throwable? = null,
) : IOException(message ?: "Failed to uninstall $installId", cause)