package com.kmtech.spacetidy.common.upgrade

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import com.kmtech.spacetidy.common.upgrade.core.UpgradeDiagnosticsGplay
import com.kmtech.spacetidy.common.upgrade.core.UpgradeRepoGplay
import javax.inject.Singleton

@InstallIn(SingletonComponent::class)
@Module
abstract class UpgradeModule {
    @Binds
    @Singleton
    abstract fun control(gplay: UpgradeRepoGplay): UpgradeRepo

    @Binds
    @Singleton
    abstract fun diagnostics(gplay: UpgradeDiagnosticsGplay): UpgradeDiagnostics

}