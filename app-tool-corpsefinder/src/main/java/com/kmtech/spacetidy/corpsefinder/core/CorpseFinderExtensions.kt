package com.kmtech.spacetidy.corpsefinder.core

val CorpseFinder.Data?.hasData: Boolean
    get() = this?.corpses?.isNotEmpty() ?: false