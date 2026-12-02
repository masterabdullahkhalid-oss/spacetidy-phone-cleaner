package com.kmtech.spacetidy.stats.core

import com.kmtech.spacetidy.common.files.APath

interface AffectedPath {
    val reportId: ReportId
    val action: Action
    val path: APath

    enum class Action {
        DELETED,
        COMPRESSED,
        ;
    }
}
