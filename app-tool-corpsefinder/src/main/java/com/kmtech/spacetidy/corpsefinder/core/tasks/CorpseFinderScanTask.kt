package com.kmtech.spacetidy.corpsefinder.core.tasks

import com.kmtech.spacetidy.corpsefinder.R
import com.kmtech.spacetidy.common.ByteFormatter
import com.kmtech.spacetidy.common.ca.caString
import com.kmtech.spacetidy.common.getQuantityString2
import com.kmtech.spacetidy.common.pkgs.Pkg
import kotlinx.parcelize.Parcelize

@Parcelize
data class CorpseFinderScanTask(
    val pkgIdFilter: Set<Pkg.Id> = emptySet(),
) : CorpseFinderTask {

    sealed interface Result : CorpseFinderTask.Result

    @Parcelize
    data class Success(
        private val itemCount: Int,
        private val recoverableSpace: Long,
    ) : Result {
        override val primaryInfo
            get() = caString {
                getQuantityString2(R.plurals.corpsefinder_result_x_corpses_found, itemCount)
            }

        override val secondaryInfo
            get() = caString {
                val (formatted, quantity) = ByteFormatter.formatSize(this, recoverableSpace)
                getQuantityString2(
                    com.kmtech.spacetidy.common.R.plurals.x_space_can_be_freed,
                    quantity,
                    formatted,
                )
            }
    }
}