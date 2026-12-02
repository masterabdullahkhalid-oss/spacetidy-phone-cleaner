package com.kmtech.spacetidy.common.files.local

import android.os.Parcelable
import com.kmtech.spacetidy.common.files.APathLookup
import com.kmtech.spacetidy.common.files.FileType
import kotlinx.parcelize.Parcelize
import java.time.Instant

@Parcelize
data class LocalPathLookup(
    override val lookedUp: LocalPath,
    override val fileType: FileType,
    override val size: Long,
    override val modifiedAt: Instant,
    override val target: LocalPath?
) : APathLookup<LocalPath>, Parcelable