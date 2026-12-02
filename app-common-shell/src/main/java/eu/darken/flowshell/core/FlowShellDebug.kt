package eu.darken.flowshell.core

import com.kmtech.spacetidy.common.debug.Bugs

object FlowShellDebug {
    var isDebug: Boolean = Bugs.isTrace
    internal var tag = "SDMSE:FS"
}