package com.kmtech.spacetidy.stats.core

import com.kmtech.spacetidy.common.pkgs.Pkg

interface AffectedPkg {
    val reportId: ReportId
    val action: Action
    val pkgId: Pkg.Id

    enum class Action {
        EXPORTED,
        STOPPED,
        ENABLED,
        DISABLED,
        DELETED,
        ARCHIVED,
        RESTORED,
        ;
    }
}
