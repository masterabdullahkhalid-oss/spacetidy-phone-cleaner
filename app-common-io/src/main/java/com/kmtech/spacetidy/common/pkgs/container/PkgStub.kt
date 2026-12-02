package com.kmtech.spacetidy.common.pkgs.container

import android.content.Context
import android.graphics.drawable.Drawable
import com.kmtech.spacetidy.common.ca.CaString
import com.kmtech.spacetidy.common.pkgs.Pkg

data class PkgStub(override val id: Pkg.Id) : Pkg {
    override val label: CaString?
        get() = null
    override val icon: ((Context) -> Drawable)?
        get() = null
}

fun Pkg.Id.toStub(): PkgStub = PkgStub(this)
