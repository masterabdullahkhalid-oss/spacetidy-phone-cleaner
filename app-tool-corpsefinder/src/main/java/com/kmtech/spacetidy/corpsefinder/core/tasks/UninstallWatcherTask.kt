package com.kmtech.spacetidy.corpsefinder.core.tasks

import com.kmtech.spacetidy.common.ByteFormatter
import com.kmtech.spacetidy.common.ca.CaString
import com.kmtech.spacetidy.common.ca.caString
import com.kmtech.spacetidy.common.files.APath
import com.kmtech.spacetidy.common.getQuantityString2
import com.kmtech.spacetidy.common.pkgs.Pkg
import com.kmtech.spacetidy.corpsefinder.R
import com.kmtech.spacetidy.stats.core.ReportDetails
import com.kmtech.spacetidy.stats.core.Reportable
import kotlinx.parcelize.Parcelize

@Parcelize
data class UninstallWatcherTask(
    val target: Pkg.Id,
    val autoDelete: Boolean,
) : CorpseFinderTask, Reportable {

    sealed interface Result : CorpseFinderTask.Result

    @Parcelize
    data class Success(
        private val foundItems: Int,
        override val affectedSpace: Long,
        override val affectedPaths: Set<APath>,
    ) : Result, ReportDetails, ReportDetails.AffectedSpace, ReportDetails.AffectedPaths {

        override val primaryInfo: CaString
            get() = caString {
                if (affectedPaths.isEmpty()) {
                    getQuantityString2(R.plurals.corpsefinder_result_x_corpses_found, foundItems)
                } else {
                    getQuantityString2(R.plurals.corpsefinder_result_x_corpses_deleted, affectedPaths.size)
                }
            }

        override val secondaryInfo: CaString
            get() = caString {
                val (formatted, quantity) = ByteFormatter.formatSize(this, affectedSpace)
                getQuantityString2(
                    com.kmtech.spacetidy.common.R.plurals.general_result_x_space_freed,
                    quantity,
                    formatted,
                )
            }
    }
}