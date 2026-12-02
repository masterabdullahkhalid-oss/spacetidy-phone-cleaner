package com.kmtech.spacetidy.systemcleaner.core.filter.custom

import com.kmtech.spacetidy.common.datastore.value
import com.kmtech.spacetidy.common.debug.logging.log
import com.kmtech.spacetidy.common.debug.logging.logTag
import com.kmtech.spacetidy.systemcleaner.core.SystemCleanerSettings
import com.kmtech.spacetidy.systemcleaner.core.filter.FilterIdentifier
import kotlinx.coroutines.flow.first


suspend fun CustomFilterRepo.currentConfigs() = configs.first()


suspend fun SystemCleanerSettings.toggleCustomFilter(filterId: FilterIdentifier, enabled: Boolean? = null) {
    log(TAG) { "toggleCustomFilter($filterId, $enabled)" }
    enabledCustomFilter.update {
        if (it.contains(filterId) || enabled == false) it - filterId else it + filterId
    }
}

suspend fun SystemCleanerSettings.clearCustomFilter(filterId: FilterIdentifier) {
    log(TAG) { "clearCustomFilter($filterId)" }
    enabledCustomFilter.update { it - filterId }
}

suspend fun SystemCleanerSettings.isCustomFilterEnabled(filterId: FilterIdentifier): Boolean {
    return enabledCustomFilter.value().contains(filterId)
}

private val TAG = logTag("SystemCleaner", "CustomFilter")