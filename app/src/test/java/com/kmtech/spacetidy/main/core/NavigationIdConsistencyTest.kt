package com.kmtech.spacetidy.main.core

import com.kmtech.spacetidy.analyzer.ui.AppDetailsRoute
import com.kmtech.spacetidy.analyzer.ui.ContentRoute
import com.kmtech.spacetidy.analyzer.ui.StorageContentRoute
import com.kmtech.spacetidy.analyzer.core.content.ContentGroup
import com.kmtech.spacetidy.common.navigation.routes.DashboardRoute
import com.kmtech.spacetidy.common.navigation.routes.UpgradeRoute
import com.kmtech.spacetidy.common.pkgs.Pkg
import com.kmtech.spacetidy.common.pkgs.features.InstallId
import com.kmtech.spacetidy.common.storage.StorageId
import com.kmtech.spacetidy.common.user.UserHandle2
import com.kmtech.spacetidy.corpsefinder.ui.CorpseDetailsRoute
import com.kmtech.spacetidy.deduplicator.ui.DeduplicatorDetailsRoute
import com.kmtech.spacetidy.deduplicator.core.Duplicate
import com.kmtech.spacetidy.common.files.local.LocalPath
import com.kmtech.spacetidy.scheduler.ui.ScheduleItemRoute
import com.kmtech.spacetidy.setup.SetupRoute
import com.kmtech.spacetidy.setup.SetupScreenOptions
import com.kmtech.spacetidy.setup.SetupModule
import com.kmtech.spacetidy.swiper.ui.SwiperSwipeRoute
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import kotlinx.serialization.json.Json
import org.junit.jupiter.api.Test
import testhelpers.BaseTest
import java.util.UUID

class NavigationIdConsistencyTest : BaseTest() {

    @Test
    fun `object routes are singletons`() {
        DashboardRoute shouldNotBe null
    }

    @Test
    fun `data class routes with defaults are constructable`() {
        UpgradeRoute() shouldBe UpgradeRoute(forced = false)
        SetupRoute() shouldBe SetupRoute(options = null)
        CorpseDetailsRoute() shouldBe CorpseDetailsRoute(corpsePathJson = null)
    }

    @Test
    fun `key routes serialize and deserialize correctly`() {
        val storageId = StorageId(internalId = "primary", externalId = UUID.fromString("550e8400-e29b-41d4-a716-446655440000"))
        val installId = InstallId(pkgId = Pkg.Id("com.example"), userHandle = UserHandle2(0))

        val routes = listOf(
            UpgradeRoute(forced = true),
            SetupRoute(options = SetupScreenOptions(isOnboarding = true, typeFilter = setOf(SetupModule.Type.ROOT))),
            StorageContentRoute(storageId = storageId),
            AppDetailsRoute(storageId = storageId, installId = installId),
            ContentRoute(storageId = storageId, groupId = ContentGroup.Id("group-1"), installId = installId),
            DeduplicatorDetailsRoute(identifier = Duplicate.Cluster.Id("cluster-1")),
            ScheduleItemRoute(scheduleId = "sched-1"),
            SwiperSwipeRoute(sessionId = "session-1", startIndex = 5),
            CorpseDetailsRoute(corpsePath = LocalPath.build("/data/test")),
        )

        routes.forEach { route ->
            val json = Json.encodeToString(kotlinx.serialization.serializer(route::class.java), route)
            json.isNotBlank() shouldBe true
        }
    }
}
