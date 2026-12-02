@file:UseSerializers(APathSerializer::class)

package com.kmtech.spacetidy.common.previews

import android.os.Parcelable
import com.kmtech.spacetidy.common.files.APath
import com.kmtech.spacetidy.common.serialization.APathSerializer
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable
import kotlinx.serialization.UseSerializers

@Serializable
@Parcelize
data class PreviewOptions(
    val paths: List<APath>,
    val position: Int = 0,
) : Parcelable {

    constructor(path: APath) : this(paths = listOf(path))

}
