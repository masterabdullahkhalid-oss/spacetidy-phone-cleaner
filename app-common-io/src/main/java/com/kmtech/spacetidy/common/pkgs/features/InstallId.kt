package com.kmtech.spacetidy.common.pkgs.features

import android.os.Parcelable
import com.kmtech.spacetidy.common.pkgs.Pkg
import com.kmtech.spacetidy.common.user.UserHandle2
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

@Serializable
@Parcelize
data class InstallId(
    val pkgId: Pkg.Id,
    val userHandle: UserHandle2,
) : Parcelable