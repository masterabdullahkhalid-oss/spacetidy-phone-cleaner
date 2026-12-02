package com.kmtech.spacetidy.common.pkgs.container

import android.content.Context
import android.content.pm.PackageInfo
import android.graphics.drawable.Drawable
import androidx.appcompat.content.res.AppCompatResources
import com.kmtech.spacetidy.common.ca.CaString
import com.kmtech.spacetidy.common.ca.caString
import com.kmtech.spacetidy.common.ca.cache
import com.kmtech.spacetidy.common.io.R
import com.kmtech.spacetidy.common.pkgs.Pkg
import com.kmtech.spacetidy.common.pkgs.features.Installed
import com.kmtech.spacetidy.common.pkgs.getIcon2
import com.kmtech.spacetidy.common.pkgs.getLabel2
import com.kmtech.spacetidy.common.pkgs.toPkgId
import com.kmtech.spacetidy.common.user.UserHandle2

data class UninstalledPkg(
    override val packageInfo: PackageInfo,
    override val userHandle: UserHandle2
) : Installed {

    override val id: Pkg.Id = packageInfo.packageName.toPkgId()

    override val label: CaString = caString { context ->
        context.packageManager.getLabel2(id) ?: id.name
    }.cache()

    override val icon: ((Context) -> Drawable)? = { context ->
        context.packageManager.getIcon2(id)
            ?: AppCompatResources.getDrawable(context, R.drawable.ic_package_variant_24)!!
    }

    override fun toString(): String = "UninstalledPkg(packageName=$packageName)"
}