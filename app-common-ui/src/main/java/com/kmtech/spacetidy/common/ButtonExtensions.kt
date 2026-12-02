package com.kmtech.spacetidy.common

import android.widget.CompoundButton
import android.widget.CompoundButton.OnCheckedChangeListener
import com.kmtech.spacetidy.common.debug.logging.Logging.Priority.WARN
import com.kmtech.spacetidy.common.debug.logging.asLog
import com.kmtech.spacetidy.common.debug.logging.log
import com.kmtech.spacetidy.common.debug.logging.logTag
import com.kmtech.spacetidy.common.reflection.getField

fun CompoundButton.setChecked2(checked: Boolean, animate: Boolean = true) {
    val currentListener = getOnCheckedChangeListener()
    if (currentListener != null) setOnCheckedChangeListener(null)

    isChecked = checked
    if (!animate) jumpDrawablesToCurrentState()

    if (currentListener != null) setOnCheckedChangeListener(currentListener)
}

fun CompoundButton.getOnCheckedChangeListener(): OnCheckedChangeListener? = try {
    val field = CompoundButton::class.getField("mOnCheckedChangeListener")
    field.get(this) as? OnCheckedChangeListener
} catch (e: Exception) {
    log(TAG, WARN) { "Failed to access CompoundButton.mOnCheckedChangeListener: ${e.asLog()}" }
    null
}


private val TAG = logTag("Button", "Extensions")
