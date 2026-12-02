package com.kmtech.spacetidy.systemcleaner.core.filter.stock

import com.kmtech.spacetidy.common.areas.DataArea.Type.SDCARD
import com.kmtech.spacetidy.common.rngString
import com.kmtech.spacetidy.systemcleaner.core.filter.SystemCleanerFilterTest
import com.kmtech.spacetidy.systemcleaner.core.sieve.SystemCrawlerSieve
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class LostDirFilterFactoryTest : SystemCleanerFilterTest() {

    @BeforeEach
    override fun setup() {
        super.setup()
    }

    @AfterEach
    override fun teardown() {
        super.teardown()
    }

    private fun create() = LostDirFilter(
        sieveFactory = object : SystemCrawlerSieve.Factory {
            override fun create(config: SystemCrawlerSieve.Config): SystemCrawlerSieve =
                SystemCrawlerSieve(config, fileForensics)
        },
        gatewaySwitch = gatewaySwitch,
    )

    @Test fun testFilter() = runTest {
        mockDefaults()
        neg(SDCARD, "LOST.DIR", Flag.Dir)
        neg(SDCARD, "somedir", Flag.Dir)
        neg(SDCARD, "somedir/LOST.DIR", Flag.Dir)
        neg(SDCARD, "LOST.DIR/$rngString", Flag.Dir)
        pos(SDCARD, "LOST.DIR/$rngString", Flag.File)
        confirm(create())
    }
}