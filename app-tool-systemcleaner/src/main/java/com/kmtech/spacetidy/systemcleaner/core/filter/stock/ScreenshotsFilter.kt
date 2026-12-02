package com.kmtech.spacetidy.systemcleaner.core.filter.stock

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.twotone.Screenshot
import androidx.compose.ui.graphics.vector.ImageVector
import dagger.Binds
import dagger.Module
import dagger.Reusable
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import com.kmtech.spacetidy.systemcleaner.R
import com.kmtech.spacetidy.common.areas.DataArea
import com.kmtech.spacetidy.common.ca.CaString
import com.kmtech.spacetidy.common.ca.caString
import com.kmtech.spacetidy.common.ca.toCaString
import com.kmtech.spacetidy.common.datastore.value
import com.kmtech.spacetidy.common.debug.logging.log
import com.kmtech.spacetidy.common.debug.logging.logTag
import com.kmtech.spacetidy.common.files.APathLookup
import com.kmtech.spacetidy.common.files.GatewaySwitch
import com.kmtech.spacetidy.common.files.segs
import com.kmtech.spacetidy.common.sieve.SegmentCriterium
import com.kmtech.spacetidy.common.sieve.SegmentCriterium.Mode
import com.kmtech.spacetidy.common.sieve.TypeCriterium
import com.kmtech.spacetidy.common.ui.formatAge
import com.kmtech.spacetidy.systemcleaner.core.SystemCleanerSettings
import com.kmtech.spacetidy.systemcleaner.core.filter.BaseSystemCleanerFilter
import com.kmtech.spacetidy.systemcleaner.core.filter.SystemCleanerFilter
import com.kmtech.spacetidy.systemcleaner.core.filter.toDeletion
import com.kmtech.spacetidy.systemcleaner.core.sieve.SystemCrawlerSieve
import javax.inject.Inject
import javax.inject.Provider


class ScreenshotsFilter @Inject constructor(
    private val sieveFactory: SystemCrawlerSieve.Factory,
    private val gatewaySwitch: GatewaySwitch,
    private val settings: SystemCleanerSettings,
) : BaseSystemCleanerFilter() {

    override val icon: ImageVector = Icons.TwoTone.Screenshot

    override suspend fun getLabel(): CaString = R.string.systemcleaner_filter_screenshots_label.toCaString()

    override suspend fun getDescription(): CaString {
        val age = settings.filterScreenshotsAge.value()
        return caString {
            getString(
                R.string.systemcleaner_filter_screenshots_summary,
                formatAge(it, age)
            )
        }
    }

    override suspend fun targetAreas(): Set<DataArea.Type> = setOf(
        DataArea.Type.SDCARD,
        DataArea.Type.PORTABLE,
    )

    private lateinit var sieve: SystemCrawlerSieve

    override suspend fun initialize() {
        val config = SystemCrawlerSieve.Config(
            targetTypes = setOf(TypeCriterium.FILE),
            areaTypes = targetAreas(),
            pfpCriteria = setOf(
                SegmentCriterium(segs("Pictures", "Screenshots"), mode = Mode.Ancestor()),
            ),
            minimumAge = settings.filterScreenshotsAge.value(),
        )
        sieve = sieveFactory.create(config)
        log(TAG) { "initialized() with $config" }
    }

    override suspend fun match(item: APathLookup<*>): SystemCleanerFilter.Match? {
        return sieve.match(item).toDeletion()
    }

    override suspend fun process(
        matches: Collection<SystemCleanerFilter.Match>
    ): Collection<SystemCleanerFilter.Processed> {
        return matches.filterIsInstance<SystemCleanerFilter.Match.Deletion>().deleteAll(gatewaySwitch)
    }

    override fun toString(): String = "${this::class.simpleName}(${hashCode()})"

    @Reusable
    class Factory @Inject constructor(
        private val settings: SystemCleanerSettings,
        private val filterProvider: Provider<ScreenshotsFilter>
    ) : SystemCleanerFilter.Factory {
        override suspend fun isEnabled(): Boolean = settings.filterScreenshotsEnabled.value()
        override suspend fun create(): SystemCleanerFilter = filterProvider.get()
    }

    @InstallIn(SingletonComponent::class)
    @Module
    abstract class DIM {
        @Binds @IntoSet abstract fun mod(mod: Factory): SystemCleanerFilter.Factory
    }

    companion object {
        private val TAG = logTag("SystemCleaner", "Filter", "Screenshots")
    }
}
