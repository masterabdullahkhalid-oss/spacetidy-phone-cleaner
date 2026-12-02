package com.kmtech.spacetidy.common.root

import kotlinx.coroutines.flow.first

suspend fun RootManager.canUseRootNow(): Boolean = useRoot.first()