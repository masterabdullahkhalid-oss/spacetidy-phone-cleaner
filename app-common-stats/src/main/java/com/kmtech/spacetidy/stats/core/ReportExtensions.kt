package com.kmtech.spacetidy.stats.core

import com.kmtech.spacetidy.common.files.APath
import com.kmtech.spacetidy.common.pkgs.Pkg

val ReportDetails.affectedCount: Int?
    get() = (this as? ReportDetails.AffectedCount)?.affectedCount

val ReportDetails.affectedSpace: Long?
    get() = (this as? ReportDetails.AffectedSpace)?.affectedSpace

val ReportDetails.affectedPaths: Collection<APath>?
    get() = (this as? ReportDetails.AffectedPaths)?.affectedPaths

val ReportDetails.affectedPkgs: Map<Pkg.Id, AffectedPkg.Action>?
    get() = (this as? ReportDetails.AffectedPkgs)?.affectedPkgs