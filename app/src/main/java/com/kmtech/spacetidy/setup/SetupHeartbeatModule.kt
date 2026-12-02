package com.kmtech.spacetidy.setup

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import com.kmtech.spacetidy.setup.inventory.InventorySetupModule
import com.kmtech.spacetidy.setup.SetupBinding

@Module
@InstallIn(SingletonComponent::class)
object SetupHeartbeatModule {

    @Provides
    @SetupBinding(SetupModule.Type.INVENTORY)
    fun inventoryHeartbeat(module: InventorySetupModule): SetupHeartbeat = SetupHeartbeat {
        if (!module.isComplete()) {
            throw IncompleteSetupException(SetupModule.Type.INVENTORY)
        }
    }
}
