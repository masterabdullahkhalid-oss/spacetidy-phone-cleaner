package com.kmtech.spacetidy.automation.core

import kotlinx.coroutines.flow.first

suspend fun AutomationManager.canUseAcsNow(): Boolean = useAcs.first()
