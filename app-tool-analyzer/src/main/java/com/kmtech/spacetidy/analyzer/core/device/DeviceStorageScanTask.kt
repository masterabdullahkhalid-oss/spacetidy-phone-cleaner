package com.kmtech.spacetidy.analyzer.core.device

import com.kmtech.spacetidy.analyzer.core.AnalyzerTask
import com.kmtech.spacetidy.common.ca.CaString
import com.kmtech.spacetidy.common.ca.toCaString
import kotlinx.parcelize.Parcelize

@Parcelize
data class DeviceStorageScanTask(
    val flag: Boolean = true,
) : AnalyzerTask {

    @Parcelize
    data class Result(
        private val itemCount: Int,
    ) : AnalyzerTask.Result {
        override val primaryInfo: CaString
            get() = com.kmtech.spacetidy.common.R.string.general_result_success_message.toCaString()
    }
}