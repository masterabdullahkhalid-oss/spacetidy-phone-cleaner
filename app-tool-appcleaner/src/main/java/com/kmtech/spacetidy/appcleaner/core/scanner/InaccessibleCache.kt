package com.kmtech.spacetidy.appcleaner.core.scanner

import com.kmtech.spacetidy.common.files.APath
import com.kmtech.spacetidy.common.pkgs.Pkg
import com.kmtech.spacetidy.common.pkgs.features.InstallId
import com.kmtech.spacetidy.common.user.UserHandle2

data class InaccessibleCache(
    val identifier: InstallId,
    val isSystemApp: Boolean,
    val itemCount: Int,
    val totalSize: Long,
    val publicSize: Long?,
    val theoreticalPaths: Set<APath>,
) {

    val pkgId: Pkg.Id
        get() = identifier.pkgId

    val userHandle: UserHandle2
        get() = identifier.userHandle

    val privateSize: Long = totalSize - (publicSize ?: 0L)

    val isEmpty: Boolean = totalSize == 0L
}