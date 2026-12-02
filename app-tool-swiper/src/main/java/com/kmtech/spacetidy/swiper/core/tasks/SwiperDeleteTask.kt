package com.kmtech.spacetidy.swiper.core.tasks

import com.kmtech.spacetidy.common.ByteFormatter
import com.kmtech.spacetidy.common.ca.caString
import com.kmtech.spacetidy.common.files.APath
import com.kmtech.spacetidy.common.getQuantityString2
import com.kmtech.spacetidy.stats.core.ReportDetails
import com.kmtech.spacetidy.stats.core.Reportable
import kotlinx.parcelize.Parcelize

@Parcelize
data class SwiperDeleteTask(
    val sessionId: String,
) : SwiperTask, Reportable {

    sealed interface Result : SwiperTask.Result

    @Parcelize
    data class Success(
        override val affectedSpace: Long,
        override val affectedPaths: Set<APath>,
    ) : Result, ReportDetails.AffectedSpace, ReportDetails.AffectedPaths {

        override val primaryInfo
            get() = caString {
                getQuantityString2(
                    com.kmtech.spacetidy.swiper.R.plurals.swiper_result_x_items_deleted,
                    affectedCount,
                )
            }

        override val secondaryInfo
            get() = caString {
                val (formatted, quantity) = ByteFormatter.formatSize(this, affectedSpace)
                getQuantityString2(
                    com.kmtech.spacetidy.common.R.plurals.general_result_x_space_freed,
                    quantity,
                    formatted,
                )
            }
    }

    @Parcelize
    data class PartialSuccess(
        override val affectedSpace: Long,
        override val affectedPaths: Set<APath>,
        val failedCount: Int,
    ) : Result, ReportDetails.AffectedSpace, ReportDetails.AffectedPaths {

        override val primaryInfo
            get() = caString {
                getQuantityString2(
                    com.kmtech.spacetidy.swiper.R.plurals.swiper_result_x_items_deleted,
                    affectedCount,
                )
            }

        override val secondaryInfo
            get() = caString {
                getQuantityString2(
                    com.kmtech.spacetidy.swiper.R.plurals.swiper_result_x_items_failed,
                    failedCount,
                    failedCount,
                )
            }
    }
}
