package com.kmtech.spacetidy.analyzer.core.storage

import com.kmtech.spacetidy.analyzer.core.AnalyzerTask
import com.kmtech.spacetidy.common.ca.CaString
import com.kmtech.spacetidy.common.ca.toCaString
import com.kmtech.spacetidy.common.storage.StorageId
import kotlinx.parcelize.Parcelize

@Parcelize
data class SystemDeepScanTask(
    val storageId: StorageId,
) : AnalyzerTask {

    @Parcelize
    data class Result(
        val success: Boolean,
    ) : AnalyzerTask.Result {
        override val primaryInfo: CaString
            get() = com.kmtech.spacetidy.common.R.string.general_result_success_message.toCaString()
    }
}
