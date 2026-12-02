package com.kmtech.spacetidy.corpsefinder.core.watcher

import android.os.Parcelable
import com.kmtech.spacetidy.common.pkgs.Pkg
import kotlinx.parcelize.Parcelize

sealed interface ExternalWatcherTask : Parcelable {
    @Parcelize
    data class Delete(
        val target: Pkg.Id
    ) : ExternalWatcherTask
}