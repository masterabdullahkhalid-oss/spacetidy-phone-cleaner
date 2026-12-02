package com.kmtech.spacetidy.main.ui.settings

sealed class SettingEvents {
    data class ShowVersionInfo(val info: String) : SettingEvents()
}
