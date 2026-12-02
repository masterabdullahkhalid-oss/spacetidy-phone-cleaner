package com.kmtech.spacetidy.automation.core.errors

import kotlinx.coroutines.CancellationException

class UserCancelledAutomationException : CancellationException("User has cancelled automation")