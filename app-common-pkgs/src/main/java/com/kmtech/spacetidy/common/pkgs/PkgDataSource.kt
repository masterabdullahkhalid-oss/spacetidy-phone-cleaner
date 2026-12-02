package com.kmtech.spacetidy.common.pkgs

import com.kmtech.spacetidy.common.pkgs.features.Installed

interface PkgDataSource {
    suspend fun getPkgs(): Collection<Installed>
}