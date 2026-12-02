package com.kmtech.spacetidy.automation.core.common

import com.kmtech.spacetidy.common.pkgs.Pkg
import com.kmtech.spacetidy.common.pkgs.toPkgId

val ACSNodeInfo.pkgId: Pkg.Id get() = packageName.toString().toPkgId()