package com.kmtech.spacetidy.systemcleaner.core.tasks

import com.kmtech.spacetidy.main.core.SDMTool

sealed interface SystemCleanerTask : SDMTool.Task {
    override val type: SDMTool.Type get() = SDMTool.Type.SYSTEMCLEANER


    sealed interface Result : SDMTool.Task.Result {
        override val type: SDMTool.Type get() = SDMTool.Type.SYSTEMCLEANER
    }
}

