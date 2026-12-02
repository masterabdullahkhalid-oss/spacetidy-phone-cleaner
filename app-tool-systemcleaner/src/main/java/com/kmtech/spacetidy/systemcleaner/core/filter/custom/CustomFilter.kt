package com.kmtech.spacetidy.systemcleaner.core.filter.custom

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.twotone.FilterAlt
import androidx.compose.ui.graphics.vector.ImageVector
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import com.kmtech.spacetidy.systemcleaner.R
import com.kmtech.spacetidy.common.areas.DataArea
import com.kmtech.spacetidy.common.ca.CaString
import com.kmtech.spacetidy.common.ca.toCaString
import com.kmtech.spacetidy.common.debug.logging.log
import com.kmtech.spacetidy.common.debug.logging.logTag
import com.kmtech.spacetidy.common.files.APathLookup
import com.kmtech.spacetidy.common.files.FileType
import com.kmtech.spacetidy.common.files.GatewaySwitch
import com.kmtech.spacetidy.common.sieve.TypeCriterium
import com.kmtech.spacetidy.systemcleaner.core.filter.BaseSystemCleanerFilter
import com.kmtech.spacetidy.systemcleaner.core.filter.FilterIdentifier
import com.kmtech.spacetidy.systemcleaner.core.filter.SystemCleanerFilter
import com.kmtech.spacetidy.systemcleaner.core.sieve.SystemCrawlerSieve

class CustomFilter @AssistedInject constructor(
    @Assisted private val filterConfig: CustomFilterConfig,
    private val systemCrawlerSieveFactory: SystemCrawlerSieve.Factory,
    private val gatewaySwitch: GatewaySwitch,
) : BaseSystemCleanerFilter() {

    override val identifier: FilterIdentifier = filterConfig.identifier

    override val icon: ImageVector = Icons.TwoTone.FilterAlt

    override suspend fun getLabel(): CaString = filterConfig.label.toCaString()

    override suspend fun getDescription(): CaString = R.string.systemcleaner_customfilter_label.toCaString()

    override suspend fun targetAreas(): Set<DataArea.Type> = filterConfig.areas ?: DataArea.Type.entries.toSet()

    private lateinit var sieve: SystemCrawlerSieve

    override suspend fun initialize() {
        val sieveConfig = SystemCrawlerSieve.Config(
            areaTypes = targetAreas(),
            targetTypes = filterConfig.fileTypes?.map {
                when (it) {
                    FileType.DIRECTORY -> TypeCriterium.DIRECTORY
                    FileType.SYMBOLIC_LINK -> TypeCriterium.FILE
                    FileType.FILE -> TypeCriterium.FILE
                    FileType.UNKNOWN -> TypeCriterium.FILE
                }
            }?.toSet(),
            pathCriteria = filterConfig.pathCriteria,
            nameCriteria = filterConfig.nameCriteria,
            pathExclusions = filterConfig.exclusionCriteria,
            minimumSize = filterConfig.sizeMinimum,
            maximumSize = filterConfig.sizeMaximum,
            minimumAge = filterConfig.ageMinimum,
            maximumAge = filterConfig.ageMaximum,
            pathRegexes = filterConfig.pathRegexes,
        )
        sieve = systemCrawlerSieveFactory.create(sieveConfig)
        log(TAG) { "initialized()" }
    }

    override suspend fun match(item: APathLookup<*>): SystemCleanerFilter.Match? {
        if (!sieve.match(item).matches) return null

        return SystemCleanerFilter.Match.Deletion(item)
    }

    override suspend fun process(
        matches: Collection<SystemCleanerFilter.Match>
    ): Collection<SystemCleanerFilter.Processed> {
        return matches.filterIsInstance<SystemCleanerFilter.Match.Deletion>().deleteAll(gatewaySwitch)
    }

    override fun toString(): String = "${this::class.simpleName}(${filterConfig.label})"

    @AssistedFactory
    interface Factory {
        fun create(filterConfig: CustomFilterConfig): CustomFilter
    }

    companion object {
        private val TAG = logTag("SystemCleaner", "Filter", "Custom")
    }
}
