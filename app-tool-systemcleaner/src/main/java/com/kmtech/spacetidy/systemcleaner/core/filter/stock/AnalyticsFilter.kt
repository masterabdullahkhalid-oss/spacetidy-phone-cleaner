package com.kmtech.spacetidy.systemcleaner.core.filter.stock

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.twotone.Analytics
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
import com.kmtech.spacetidy.common.ca.toCaString
import com.kmtech.spacetidy.common.datastore.value
import com.kmtech.spacetidy.common.debug.logging.log
import com.kmtech.spacetidy.common.debug.logging.logTag
import com.kmtech.spacetidy.common.files.APathLookup
import com.kmtech.spacetidy.common.files.GatewaySwitch
import com.kmtech.spacetidy.common.files.segs
import com.kmtech.spacetidy.common.files.toSegs
import com.kmtech.spacetidy.common.sieve.SegmentCriterium
import com.kmtech.spacetidy.common.sieve.SegmentCriterium.Mode
import com.kmtech.spacetidy.common.sieve.TypeCriterium
import com.kmtech.spacetidy.systemcleaner.core.SystemCleanerSettings
import com.kmtech.spacetidy.systemcleaner.core.filter.BaseSystemCleanerFilter
import com.kmtech.spacetidy.systemcleaner.core.filter.SystemCleanerFilter
import com.kmtech.spacetidy.systemcleaner.core.filter.toDeletion
import com.kmtech.spacetidy.systemcleaner.core.sieve.SystemCrawlerSieve
import com.kmtech.spacetidy.systemcleaner.core.sieve.SystemCrawlerSieve.Config
import java.io.File
import javax.inject.Inject
import javax.inject.Provider

class AnalyticsFilter @Inject constructor(
    private val sieveFactory: SystemCrawlerSieve.Factory,
    private val gatewaySwitch: GatewaySwitch,
) : BaseSystemCleanerFilter() {

    override val icon: ImageVector = Icons.TwoTone.Analytics

    override suspend fun getLabel(): CaString = R.string.systemcleaner_filter_analytics_label.toCaString()

    override suspend fun getDescription(): CaString = R.string.systemcleaner_filter_analytics_summary.toCaString()

    override suspend fun targetAreas(): Set<DataArea.Type> = setOf(
        DataArea.Type.SDCARD,
        DataArea.Type.PUBLIC_DATA,
        DataArea.Type.PRIVATE_DATA,
    )

    private lateinit var sieve: SystemCrawlerSieve
    private lateinit var antiTrackingSieve: SystemCrawlerSieve

    override suspend fun initialize() {
        val pathContains = setOf(
            SegmentCriterium(segs(".bugsense"), mode = Mode.Contain())
        )
        val regexes = setOf(
            Regex("^(?:[\\W\\w]+/\\.(?:bugsense))$".replace("/", "\\" + File.separator))
        )

        val config = Config(
            areaTypes = targetAreas(),
            targetTypes = setOf(TypeCriterium.FILE),
            pathCriteria = pathContains,
            pathRegexes = regexes,
        )
        sieve = sieveFactory.create(config)
        log(TAG) { "initialized() with $config" }

        val antiTracking = Config(
            areaTypes = setOf(DataArea.Type.SDCARD, DataArea.Type.PUBLIC_DATA),
            pfpCriteria = setOf(
                SegmentCriterium(segs(".tlocalcookieid"), Mode.Equal()),
                SegmentCriterium(segs(".INSTALLATION"), Mode.Equal()),
                SegmentCriterium(segs(".wps_preloaded_2.txt"), Mode.Equal()),
                SegmentCriterium(".UTSystemConfig/Global/Alvin2.xml".toSegs(), Mode.Equal()),
                SegmentCriterium(".DataStorage/ContextData.xml".toSegs(), Mode.Equal()),
                SegmentCriterium("com.snssdk.api.embed/cache/clientudid.dat".toSegs(), Mode.Equal()),
                SegmentCriterium("Tencent/ams/cache/meta.dat".toSegs(), Mode.Equal()),
                SegmentCriterium("com.tencent.ams/cache/meta.dat".toSegs(), Mode.Equal()),
                SegmentCriterium("backups/.SystemConfig/.cuid".toSegs(), Mode.Equal()),
                SegmentCriterium("backups/.SystemConfig/.cuid2".toSegs(), Mode.Equal()),
                SegmentCriterium("backups/.adiu".toSegs(), Mode.Equal()),
                SegmentCriterium("Mob/comm/dbs/.duid".toSegs(), Mode.Equal()),
                SegmentCriterium(segs(".mn_1006862472"), Mode.Equal()),
                SegmentCriterium(segs(".imei.txt"), Mode.Equal()),
                SegmentCriterium(segs(".DC4278477faeb9.txt"), Mode.Equal()),
                SegmentCriterium("Android/obj/.um/sysid.dat".toSegs(), Mode.Equal()),
                SegmentCriterium(".um/sysid.dat".toSegs(), Mode.Equal()),
                SegmentCriterium(".pns/.uniqueId".toSegs(), Mode.Ancestor()),
                SegmentCriterium(segs(".oukdtft"), Mode.Equal()),
                SegmentCriterium("libs/com.igexin.sdk.deviceId.db".toSegs(), Mode.Equal()),
                SegmentCriterium("data/.push_deviceid".toSegs(), Mode.Equal()),
                SegmentCriterium("msc/.2F6E2C5B63F0F83B".toSegs(), Mode.Equal()),
                SegmentCriterium(".lm_device/.lm_device_id".toSegs(), Mode.Equal()),
                SegmentCriterium("LMDevice/lm_device_id".toSegs(), Mode.Equal()),
            ),
        )
        antiTrackingSieve = sieveFactory.create(antiTracking)
        log(TAG) { "initialized() anti tracking sieve with $antiTracking" }
    }


    override suspend fun match(item: APathLookup<*>): SystemCleanerFilter.Match? {
        var match = antiTrackingSieve.match(item)
        if (!match.matches) match = sieve.match(item)
        return match.toDeletion()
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
        private val filterProvider: Provider<AnalyticsFilter>
    ) : SystemCleanerFilter.Factory {
        override suspend fun isEnabled(): Boolean = settings.filterAnalyticsEnabled.value()
        override suspend fun create(): SystemCleanerFilter = filterProvider.get()
    }

    @InstallIn(SingletonComponent::class)
    @Module
    abstract class DIM {
        @Binds @IntoSet abstract fun mod(mod: Factory): SystemCleanerFilter.Factory
    }

    companion object {
        private val TAG = logTag("SystemCleaner", "Filter", "AnalyticsFiles")
    }
}
