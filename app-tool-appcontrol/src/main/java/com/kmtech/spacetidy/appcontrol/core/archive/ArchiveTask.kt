package com.kmtech.spacetidy.appcontrol.core.archive

import com.kmtech.spacetidy.appcontrol.core.AppControlTask
import com.kmtech.spacetidy.common.ca.CaString
import com.kmtech.spacetidy.common.ca.caString
import com.kmtech.spacetidy.common.getQuantityString2
import com.kmtech.spacetidy.common.pkgs.Pkg
import com.kmtech.spacetidy.common.pkgs.features.InstallId
import com.kmtech.spacetidy.stats.core.AffectedPkg
import com.kmtech.spacetidy.stats.core.ReportDetails
import com.kmtech.spacetidy.stats.core.Reportable
import kotlinx.parcelize.Parcelize

@Parcelize
data class ArchiveTask(
    val targets: Set<InstallId> = emptySet(),
) : AppControlTask, Reportable {

    @Parcelize
    data class Result(
        val success: Set<InstallId>,
        val failed: Set<InstallId>,
        val unavailable: Set<InstallId> = emptySet(),
    ) : AppControlTask.Result, ReportDetails.AffectedPkgs {

        override val affectedPkgs: Map<Pkg.Id, AffectedPkg.Action>
            get() = success.associate { it.pkgId to AffectedPkg.Action.ARCHIVED }

        override val primaryInfo: CaString
            get() = caString {
                val clauses = listOfNotNull(
                    success.size.takeIf { it > 0 }?.let {
                        getQuantityString2(com.kmtech.spacetidy.appcontrol.R.plurals.appcontrol_archive_result_x, it)
                    },
                    failed.size.takeIf { it > 0 }?.let {
                        getQuantityString2(com.kmtech.spacetidy.common.R.plurals.result_x_failed, it)
                    },
                )
                when {
                    clauses.isEmpty() -> getQuantityString2(
                        com.kmtech.spacetidy.appcontrol.R.plurals.appcontrol_archive_result_x,
                        success.size,
                    )

                    else -> clauses.joinToString(", ")
                }
            }
    }
}
