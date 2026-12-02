package com.kmtech.spacetidy.corpsefinder.core.watcher

import com.kmtech.spacetidy.common.ca.CaString
import com.kmtech.spacetidy.common.pkgs.Pkg

interface ExternalWatcherResult {
    val pkgId: Pkg.Id

    data class Scan(
        override val pkgId: Pkg.Id,
        val foundItems: Int,
    ) : ExternalWatcherResult

    data class Deletion(
        val appName: CaString?,
        override val pkgId: Pkg.Id,
        val deletedItems: Int,
        val freedSpace: Long,
    ) : ExternalWatcherResult
}