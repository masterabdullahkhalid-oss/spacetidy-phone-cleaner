package com.kmtech.spacetidy.automation.core.errors

open class InvalidSystemStateException(
    message: String,
) : PlanAbortException(message)
