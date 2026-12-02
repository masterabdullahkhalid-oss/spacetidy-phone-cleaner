package com.kmtech.spacetidy.common.files

import androidx.annotation.StringRes

@get:StringRes
val FileType.labelRes: Int
    get() = when (this) {
        FileType.DIRECTORY -> com.kmtech.spacetidy.common.R.string.file_type_directory
        FileType.SYMBOLIC_LINK -> com.kmtech.spacetidy.common.R.string.file_type_symbolic_link
        FileType.FILE -> com.kmtech.spacetidy.common.R.string.file_type_file
        FileType.UNKNOWN -> com.kmtech.spacetidy.common.R.string.file_type_unknown
    }
