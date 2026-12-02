package com.kmtech.spacetidy.common.user

import android.os.UserHandle
import com.kmtech.spacetidy.common.BuildConfigWrap
import com.kmtech.spacetidy.common.debug.logging.Logging.Priority.WARN
import com.kmtech.spacetidy.common.debug.logging.asLog
import com.kmtech.spacetidy.common.debug.logging.log
import com.kmtech.spacetidy.common.pkgs.features.InstallId
import com.kmtech.spacetidy.common.pkgs.toPkgId
import com.kmtech.spacetidy.common.user.UserManager2.Companion.TAG


suspend fun UserManager2.ourInstall() = InstallId(
    pkgId = BuildConfigWrap.APPLICATION_ID.toPkgId(),
    userHandle = currentUser().handle
)


internal fun UserHandle.getIdentifier(): Int? {
    return try {
        val getIdentifier = this.javaClass.getMethod("getIdentifier")
        getIdentifier.invoke(this) as Int
    } catch (e: Exception) {
        log(TAG, WARN) { "UserHandle.getIdentifier(): Failed to use reflective access on getIdentifier: ${e.asLog()} " }
        null
    }
}