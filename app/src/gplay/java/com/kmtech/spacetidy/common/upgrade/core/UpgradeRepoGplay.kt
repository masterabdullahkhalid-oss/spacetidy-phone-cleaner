package com.kmtech.spacetidy.common.upgrade.core

import com.kmtech.spacetidy.common.upgrade.UpgradeRepo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UpgradeRepoGplay @Inject constructor() : UpgradeRepo {
    override val storeSite: String = "https://play.google.com/store/apps/details?id=com.kmtech.spacetidy"
    override val upgradeSite: String = storeSite
    override val betaSite: String = "https://play.google.com/apps/testing/com.kmtech.spacetidy"

    override val upgradeInfo: Flow<UpgradeRepo.Info> = flowOf(FreeInfo)

    override suspend fun refresh() = Unit

    private data object FreeInfo : UpgradeRepo.Info {
        override val type: UpgradeRepo.Type = UpgradeRepo.Type.GPLAY
        override val isPro: Boolean = true
        override val isSettled: Boolean = true
        override val upgradedAt: Instant? = null
        override val error: Throwable? = null
    }
}