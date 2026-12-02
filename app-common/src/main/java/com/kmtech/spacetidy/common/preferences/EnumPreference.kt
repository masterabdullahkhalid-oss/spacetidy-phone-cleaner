package com.kmtech.spacetidy.common.preferences

import com.kmtech.spacetidy.common.ca.CaString

interface EnumPreference<T : Enum<T>> {
    val label: CaString
}