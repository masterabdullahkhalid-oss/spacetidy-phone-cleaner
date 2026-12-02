package com.kmtech.spacetidy.appcontrol.core.toggle

import dagger.Reusable
import com.kmtech.spacetidy.common.coroutine.AppScope
import com.kmtech.spacetidy.common.coroutine.DispatcherProvider
import com.kmtech.spacetidy.common.debug.logging.Logging.Priority.INFO
import com.kmtech.spacetidy.common.debug.logging.log
import com.kmtech.spacetidy.common.debug.logging.logTag
import com.kmtech.spacetidy.common.pkgs.features.InstallId
import com.kmtech.spacetidy.common.pkgs.pkgops.PkgOps
import com.kmtech.spacetidy.common.sharedresource.HasSharedResource
import com.kmtech.spacetidy.common.sharedresource.SharedResource
import com.kmtech.spacetidy.common.sharedresource.adoptChildResource
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.plus
import javax.inject.Inject

@Reusable
class ComponentToggler @Inject constructor(
    @AppScope private val appScope: CoroutineScope,
    dispatcherProvider: DispatcherProvider,
    private val pkgOps: PkgOps,
) : HasSharedResource<Any> {

    override val sharedResource = SharedResource.createKeepAlive(TAG, appScope + dispatcherProvider.IO)

    suspend fun changePackageState(installId: InstallId, enabled: Boolean) {
        log(TAG, INFO) { "changePackageState($installId,$enabled)" }
        adoptChildResource(pkgOps)
        pkgOps.changePackageState(installId, enabled)
    }

    companion object {
        private val TAG = logTag("AppControl", "ComponentToggler")
    }
}