package com.kmtech.spacetidy.common.upgrade.core

import com.kmtech.spacetidy.common.upgrade.UpgradeDiagnostics
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UpgradeDiagnosticsGplay @Inject constructor() : UpgradeDiagnostics {
    override suspend fun debugInfo(): String? = null
}