package com.kmtech.spacetidy.appcontrol.core.forcestop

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
data class ForceStopTask(
    val targets: Set<InstallId> = emptySet(),
    // An explicit user decision for a specific app may target packages that automated
    // (multi-app) force-stops must skip, e.g. System UI.
    val allowOffLimits: Boolean = false,
) : AppControlTask, Reportable {

    @Parcelize
    data class Result(
        val success: Set<InstallId>,
        val failed: Set<InstallId>,
    ) : AppControlTask.Result, ReportDetails.AffectedPkgs {

        override val affectedPkgs: Map<Pkg.Id, AffectedPkg.Action>
            get() = success.associate { it.pkgId to AffectedPkg.Action.STOPPED }

        val isSuccess: Boolean
            get() = success.isNotEmpty() && failed.isEmpty()

        override val primaryInfo: CaString
            get() = caString {
                val clauses = listOfNotNull(
                    success.size.takeIf { it > 0 }?.let {
                        getQuantityString2(com.kmtech.spacetidy.appcontrol.R.plurals.appcontrol_force_stop_result_message_x, it)
                    },
                    failed.size.takeIf { it > 0 }?.let {
                        getQuantityString2(com.kmtech.spacetidy.common.R.plurals.result_x_failed, it)
                    },
                )
                when {
                    clauses.isEmpty() -> getQuantityString2(
                        com.kmtech.spacetidy.appcontrol.R.plurals.appcontrol_force_stop_result_message_x,
                        success.size,
                    )

                    else -> clauses.joinToString(", ")
                }
            }
    }
}