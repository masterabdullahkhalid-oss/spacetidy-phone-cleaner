package com.kmtech.spacetidy.systemcleaner.core

val SystemCleaner.Data?.hasData: Boolean
    get() = this?.filterContents?.isNotEmpty() ?: false