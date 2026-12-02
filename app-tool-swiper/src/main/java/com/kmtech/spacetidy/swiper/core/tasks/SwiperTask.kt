package com.kmtech.spacetidy.swiper.core.tasks

import com.kmtech.spacetidy.main.core.SDMTool

sealed interface SwiperTask : SDMTool.Task {
    override val type: SDMTool.Type get() = SDMTool.Type.SWIPER

    sealed interface Result : SDMTool.Task.Result {
        override val type: SDMTool.Type get() = SDMTool.Type.SWIPER
    }
}
