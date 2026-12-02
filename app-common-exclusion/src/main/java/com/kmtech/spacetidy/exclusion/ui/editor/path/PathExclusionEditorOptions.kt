@file:UseSerializers(APathSerializer::class)

package com.kmtech.spacetidy.exclusion.ui.editor.path

import android.os.Parcelable
import com.kmtech.spacetidy.common.files.APath
import com.kmtech.spacetidy.common.serialization.APathSerializer
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable
import kotlinx.serialization.UseSerializers

@Serializable
@Parcelize
data class PathExclusionEditorOptions(
    val targetPath: APath,
) : Parcelable