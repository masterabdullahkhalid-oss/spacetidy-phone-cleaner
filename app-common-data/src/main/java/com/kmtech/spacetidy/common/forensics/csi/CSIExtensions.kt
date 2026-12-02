package com.kmtech.spacetidy.common.forensics.csi

import com.kmtech.spacetidy.common.clutter.Marker
import com.kmtech.spacetidy.common.forensics.AreaInfo
import com.kmtech.spacetidy.common.forensics.Owner


fun Marker.Match.toOwners(areaInfo: AreaInfo) = this.packageNames.map {
    Owner(
        pkgId = it,
        flags = flags,
        userHandle = areaInfo.userHandle,
    )
}