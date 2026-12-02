package com.kmtech.spacetidy.common.pkgs.container

import android.content.Context
import android.content.pm.PackageInfo
import android.graphics.drawable.Drawable
import androidx.core.content.ContextCompat
import com.kmtech.spacetidy.common.ca.CaString
import com.kmtech.spacetidy.common.ca.caString
import com.kmtech.spacetidy.common.ca.cache
import com.kmtech.spacetidy.common.io.R
import com.kmtech.spacetidy.common.pkgs.AKnownPkg
import com.kmtech.spacetidy.common.pkgs.Pkg
import com.kmtech.spacetidy.common.pkgs.features.PermissionDetails
import com.kmtech.spacetidy.common.pkgs.features.PkgInfo
import com.kmtech.spacetidy.common.pkgs.getIcon2
import com.kmtech.spacetidy.common.pkgs.getLabel2

data class PkgArchive(
    override val id: Pkg.Id,
    override val packageInfo: PackageInfo
) : PkgInfo, PermissionDetails {

    override val label: CaString = caString { context ->
        context.packageManager.getLabel2(id)?.let { return@caString it }

        AKnownPkg.values
            .singleOrNull { it.id == id }
            ?.labelRes
            ?.let { return@caString context.getString(it) }

        id.name
    }.cache()

    override val icon: ((Context) -> Drawable)? = { context ->
        context.packageManager.getIcon2(id)
            ?: AKnownPkg.values.singleOrNull { it.id == id }?.icon?.invoke(context)
            ?: ContextCompat.getDrawable(context, R.drawable.ic_default_app_icon_24)!!
    }
}
