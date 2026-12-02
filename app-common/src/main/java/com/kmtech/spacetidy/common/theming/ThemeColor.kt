package com.kmtech.spacetidy.common.theming

import com.kmtech.spacetidy.common.R
import com.kmtech.spacetidy.common.ca.CaString
import com.kmtech.spacetidy.common.ca.toCaString
import com.kmtech.spacetidy.common.preferences.EnumPreference
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class ThemeColor(override val label: CaString) : EnumPreference<ThemeColor> {
    @SerialName("GREEN") GREEN(R.string.app_name.toCaString()),
    @SerialName("SUNSET") SUNSET(R.string.ui_theme_color_sunset_label.toCaString()),
    @SerialName("AMOLED") AMOLED(R.string.ui_theme_color_amoled_label.toCaString()),
}
