package com.kmtech.spacetidy.appcontrol.core

import com.kmtech.spacetidy.main.core.SDMTool

interface AppControlTask : SDMTool.Task {
    override val type: SDMTool.Type get() = SDMTool.Type.APPCONTROL

    interface Result : SDMTool.Task.Result {
        override val type: SDMTool.Type get() = SDMTool.Type.APPCONTROL
    }
}

