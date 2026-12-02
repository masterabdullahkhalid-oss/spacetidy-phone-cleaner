package com.kmtech.spacetidy.common.pkgs.features

import com.kmtech.spacetidy.common.pkgs.Pkg

interface AppStore : Pkg {

    val storeLabel: String

    val urlGenerator: ((Pkg.Id) -> String)?
        get() = null
}