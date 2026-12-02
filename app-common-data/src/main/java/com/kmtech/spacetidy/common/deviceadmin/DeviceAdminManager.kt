package com.kmtech.spacetidy.common.deviceadmin

import android.app.admin.DevicePolicyManager
import dagger.Reusable
import com.kmtech.spacetidy.common.pkgs.Pkg
import com.kmtech.spacetidy.common.pkgs.toPkgId
import javax.inject.Inject


@Reusable class DeviceAdminManager @Inject constructor(
    private val devicePolicyManager: DevicePolicyManager,
) {

    suspend fun getDeviceAdmins(): Set<Pkg.Id> = devicePolicyManager
        .activeAdmins
        ?.map { it.packageName.toPkgId() }
        ?.toSet()
        ?: emptySet()
}