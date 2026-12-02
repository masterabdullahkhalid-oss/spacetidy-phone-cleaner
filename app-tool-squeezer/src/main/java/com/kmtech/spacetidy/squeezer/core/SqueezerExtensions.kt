package com.kmtech.spacetidy.squeezer.core

val Squeezer.Data?.hasData: Boolean
    get() = this?.media?.isNotEmpty() ?: false
