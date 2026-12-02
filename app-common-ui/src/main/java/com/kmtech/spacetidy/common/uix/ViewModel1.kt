package com.kmtech.spacetidy.common.uix

import androidx.annotation.CallSuper
import androidx.lifecycle.ViewModel
import com.kmtech.spacetidy.common.debug.logging.log

abstract class ViewModel1(
    open val tag: String = "ViewModel",
) : ViewModel() {

    @CallSuper
    override fun onCleared() {
        log(tag) { "onCleared()" }
        super.onCleared()
    }
}
