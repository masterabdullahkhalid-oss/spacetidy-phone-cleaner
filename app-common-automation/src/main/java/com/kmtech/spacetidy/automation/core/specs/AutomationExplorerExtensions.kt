package com.kmtech.spacetidy.automation.core.specs

import android.content.res.Resources
import android.view.View
import com.kmtech.spacetidy.common.locale.toList


fun AutomationExplorer.Context.getLocales() = Resources.getSystem().configuration.locales.toList()

fun AutomationExplorer.Context.isSystemLayoutRtl(): Boolean =
    Resources.getSystem().configuration.layoutDirection == View.LAYOUT_DIRECTION_RTL
