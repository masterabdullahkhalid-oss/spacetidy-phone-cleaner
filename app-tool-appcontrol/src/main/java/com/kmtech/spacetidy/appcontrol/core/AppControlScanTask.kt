package com.kmtech.spacetidy.appcontrol.core

import com.kmtech.spacetidy.common.ca.CaString
import com.kmtech.spacetidy.common.ca.toCaString
import com.kmtech.spacetidy.common.pkgs.Pkg
import kotlinx.parcelize.Parcelize

@Parcelize
data class AppControlScanTask(
    val pkgIdFilter: Set<Pkg.Id> = emptySet(),
    val refreshPkgCache: Boolean,
    val loadInfoScreenTime: Boolean,
    val loadInfoSize: Boolean,
    val loadInfoActive: Boolean,
    val includeMultiUser: Boolean,
) : AppControlTask {

    @Parcelize
    data class Result(
        private val itemCount: Int,
    ) : AppControlTask.Result {
        override val primaryInfo: CaString
            get() = com.kmtech.spacetidy.common.R.string.general_result_success_message.toCaString()
    }
}