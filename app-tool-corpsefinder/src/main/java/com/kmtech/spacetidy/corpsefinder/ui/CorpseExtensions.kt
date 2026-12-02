package com.kmtech.spacetidy.corpsefinder.ui

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.twotone.FolderShared
import androidx.compose.material.icons.twotone.Inventory2
import androidx.compose.material.icons.twotone.LocalLibrary
import androidx.compose.material.icons.twotone.PermMedia
import androidx.compose.material.icons.twotone.SdStorage
import androidx.compose.material.icons.twotone.SportsEsports
import androidx.compose.material.icons.twotone.VisibilityOff
import androidx.compose.ui.graphics.vector.ImageVector
import com.kmtech.spacetidy.common.compose.icons.Artboard
import com.kmtech.spacetidy.common.compose.icons.Ghost
import com.kmtech.spacetidy.common.compose.icons.SdmIcons
import com.kmtech.spacetidy.common.compose.icons.Turbine
import com.kmtech.spacetidy.corpsefinder.core.filter.AppAsecFileCorpseFilter
import com.kmtech.spacetidy.corpsefinder.core.filter.AppLibCorpseFilter
import com.kmtech.spacetidy.corpsefinder.core.filter.AppSourceCorpseFilter
import com.kmtech.spacetidy.corpsefinder.core.filter.AppSourcePrivateCorpseFilter
import com.kmtech.spacetidy.corpsefinder.core.filter.ArtProfilesCorpseFilter
import com.kmtech.spacetidy.corpsefinder.core.filter.CorpseFilter
import com.kmtech.spacetidy.corpsefinder.core.filter.DalvikCorpseFilter
import com.kmtech.spacetidy.corpsefinder.core.filter.PrivateDataCorpseFilter
import com.kmtech.spacetidy.corpsefinder.core.filter.PublicDataCorpseFilter
import com.kmtech.spacetidy.corpsefinder.core.filter.PublicMediaCorpseFilter
import com.kmtech.spacetidy.corpsefinder.core.filter.PublicObbCorpseFilter
import com.kmtech.spacetidy.corpsefinder.core.filter.SdcardCorpseFilter
import kotlin.reflect.KClass

@get:StringRes
val <T : CorpseFilter> KClass<T>.labelRes: Int
    get() = when (this) {
        SdcardCorpseFilter::class -> com.kmtech.spacetidy.corpsefinder.R.string.corpsefinder_filter_sdcard_label
        PublicMediaCorpseFilter::class -> com.kmtech.spacetidy.corpsefinder.R.string.corpsefinder_filter_publicmedia_label
        PublicDataCorpseFilter::class -> com.kmtech.spacetidy.corpsefinder.R.string.corpsefinder_filter_publicdata_label
        PublicObbCorpseFilter::class -> com.kmtech.spacetidy.corpsefinder.R.string.corpsefinder_filter_publicobb_label
        PrivateDataCorpseFilter::class -> com.kmtech.spacetidy.corpsefinder.R.string.corpsefinder_filter_privatedata_label
        DalvikCorpseFilter::class -> com.kmtech.spacetidy.corpsefinder.R.string.corpsefinder_filter_dalvik_label
        ArtProfilesCorpseFilter::class -> com.kmtech.spacetidy.corpsefinder.R.string.corpsefinder_filter_artprofiles_label
        AppLibCorpseFilter::class -> com.kmtech.spacetidy.corpsefinder.R.string.corpsefinder_filter_applib_label
        AppSourceCorpseFilter::class -> com.kmtech.spacetidy.corpsefinder.R.string.corpsefinder_filter_appsource_label
        AppSourcePrivateCorpseFilter::class -> com.kmtech.spacetidy.corpsefinder.R.string.corpsefinder_filter_appsource_private_label
        AppAsecFileCorpseFilter::class -> com.kmtech.spacetidy.corpsefinder.R.string.corpsefinder_filter_appasec_label
        else -> com.kmtech.spacetidy.common.R.string.general_todo_msg
    }

val <T : CorpseFilter> KClass<T>.icon: ImageVector
    get() = when (this) {
        SdcardCorpseFilter::class -> Icons.TwoTone.SdStorage
        PublicMediaCorpseFilter::class -> Icons.TwoTone.PermMedia
        PublicDataCorpseFilter::class -> Icons.TwoTone.SdStorage
        PublicObbCorpseFilter::class -> Icons.TwoTone.SportsEsports
        PrivateDataCorpseFilter::class -> Icons.TwoTone.VisibilityOff
        DalvikCorpseFilter::class -> SdmIcons.Turbine
        ArtProfilesCorpseFilter::class -> SdmIcons.Artboard
        AppLibCorpseFilter::class -> Icons.TwoTone.LocalLibrary
        AppSourceCorpseFilter::class -> Icons.TwoTone.Inventory2
        AppSourcePrivateCorpseFilter::class -> Icons.TwoTone.FolderShared
        AppAsecFileCorpseFilter::class -> Icons.TwoTone.FolderShared
        else -> SdmIcons.Ghost
    }
