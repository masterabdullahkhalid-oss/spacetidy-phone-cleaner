package com.kmtech.spacetidy.common.forensics.csi

import com.kmtech.spacetidy.common.forensics.AreaInfo
import com.kmtech.spacetidy.common.forensics.CSIProcessor
import com.kmtech.spacetidy.common.forensics.Owner
import com.kmtech.spacetidy.common.pkgs.PkgRepo
import com.kmtech.spacetidy.common.pkgs.isInstalled

interface LocalCSIProcessor : CSIProcessor {

    suspend fun PkgRepo.isInstalled(owner: Owner): Boolean = this.isInstalled(owner.pkgId, owner.userHandle)

    override suspend fun findOwners(areaInfo: AreaInfo): CSIProcessor.Result {
        require(hasJurisdiction(areaInfo.type)) { "Wrong jurisdiction: ${areaInfo.type}" }
        return CSIProcessor.Result()
    }
}