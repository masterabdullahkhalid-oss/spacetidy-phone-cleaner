package com.kmtech.spacetidy.common.files.local

import android.os.Parcelable
import com.kmtech.spacetidy.common.files.APathLookup
import com.kmtech.spacetidy.common.files.APathLookupExtended
import com.kmtech.spacetidy.common.files.Ownership
import com.kmtech.spacetidy.common.files.Permissions
import kotlinx.parcelize.Parcelize

@Parcelize
data class LocalPathLookupExtended(
    val lookup: LocalPathLookup,
    override val ownership: Ownership?,
    override val permissions: Permissions?,
) : APathLookupExtended<LocalPath>, APathLookup<LocalPath> by lookup, Parcelable