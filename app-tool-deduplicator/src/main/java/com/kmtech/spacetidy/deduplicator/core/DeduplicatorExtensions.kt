package com.kmtech.spacetidy.deduplicator.core

val Deduplicator.Data?.hasData: Boolean
    get() = this?.clusters?.isNotEmpty() ?: false
