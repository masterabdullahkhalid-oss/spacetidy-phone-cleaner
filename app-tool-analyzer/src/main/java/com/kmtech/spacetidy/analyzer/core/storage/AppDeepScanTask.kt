package com.kmtech.spacetidy.analyzer.core.storage

import com.kmtech.spacetidy.analyzer.core.AnalyzerTask
import com.kmtech.spacetidy.common.ca.CaString
import com.kmtech.spacetidy.common.ca.toCaString
import com.kmtech.spacetidy.common.pkgs.features.InstallId
import com.kmtech.spacetidy.common.storage.StorageId
import kotlinx.parcelize.Parcelize

@Parcelize
data class AppDeepScanTask(
    val storageId: StorageId,
    val installId: InstallId,
) : AnalyzerTask {

    @Parcelize
    data class Result(
        private val success: Boolean,
    ) : AnalyzerTask.Result {
        override val primaryInfo: CaString
            get() = com.kmtech.spacetidy.common.R.string.general_result_success_message.toCaString()
    }
}