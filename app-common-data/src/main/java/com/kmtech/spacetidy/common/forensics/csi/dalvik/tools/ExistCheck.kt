package com.kmtech.spacetidy.common.forensics.csi.dalvik.tools

import dagger.Reusable
import com.kmtech.spacetidy.common.files.GatewaySwitch
import com.kmtech.spacetidy.common.files.exists
import com.kmtech.spacetidy.common.files.local.LocalPath
import com.kmtech.spacetidy.common.forensics.csi.dalvik.DalvikCheck
import javax.inject.Inject

@Reusable
class ExistCheck @Inject constructor(
    private val gatewaySwitch: GatewaySwitch
) : DalvikCheck {

    suspend fun check(candidates: Collection<LocalPath>): DalvikCheck.Result {
        return DalvikCheck.Result(
            hasKnownUnknownOwner = candidates.any {
                it.exists(gatewaySwitch)
            }
        )
    }
}