package com.kmtech.spacetidy.common.clutter

import com.kmtech.spacetidy.common.areas.DataArea
import com.kmtech.spacetidy.common.pkgs.Pkg

interface MarkerSource {
    suspend fun getMarkerForLocation(areaType: DataArea.Type): Collection<Marker>
    suspend fun getMarkerForPkg(pkgId: Pkg.Id): Collection<Marker>
    suspend fun match(areaType: DataArea.Type, prefixFreeBasePath: List<String>): Collection<Marker.Match>
}