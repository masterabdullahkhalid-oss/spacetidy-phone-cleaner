package com.kmtech.spacetidy.common.pkgs.pkgops.ipc

import android.os.Parcelable
import com.kmtech.spacetidy.common.pkgs.features.InstallId
import kotlinx.parcelize.Parcelize

@Parcelize
data class RunningPackagesResult(
    val pkgs: Set<InstallId>,
) : Parcelable