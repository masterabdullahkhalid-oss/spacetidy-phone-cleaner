package com.kmtech.spacetidy.common.forensics.csi.dalvik.tools

import dagger.Reusable
import com.kmtech.spacetidy.common.forensics.AreaInfo
import com.kmtech.spacetidy.common.forensics.Owner
import com.kmtech.spacetidy.common.forensics.csi.dalvik.DalvikCheck
import com.kmtech.spacetidy.common.pkgs.PkgRepo
import com.kmtech.spacetidy.common.pkgs.isInstalled
import com.kmtech.spacetidy.common.pkgs.toPkgId
import javax.inject.Inject

@Reusable
class DirNameCheck @Inject constructor(
    private val pkgRepo: PkgRepo,
) : DalvikCheck {

    suspend fun process(areaInfo: AreaInfo): DalvikCheck.Result {
        val potPkg = areaInfo.prefixFreeSegments.first().toPkgId()
        return if (pkgRepo.isInstalled(potPkg, areaInfo.userHandle)) {
            DalvikCheck.Result(setOf(Owner(potPkg, areaInfo.userHandle)))
        } else {
            return DalvikCheck.Result()
        }
    }
}