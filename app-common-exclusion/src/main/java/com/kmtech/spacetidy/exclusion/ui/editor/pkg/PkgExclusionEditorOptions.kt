package com.kmtech.spacetidy.exclusion.ui.editor.pkg

import android.os.Parcelable
import com.kmtech.spacetidy.common.pkgs.Pkg
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

@Serializable
@Parcelize
data class PkgExclusionEditorOptions(
    val targetPkgId: Pkg.Id,
) : Parcelable