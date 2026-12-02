package com.kmtech.spacetidy.setup

import android.content.Intent
import com.kmtech.spacetidy.common.permissions.Permission
import com.kmtech.spacetidy.setup.automation.AutomationSetupModule
import com.kmtech.spacetidy.setup.saf.SAFSetupModule

sealed interface SetupEvents {
    data class SafRequestAccess(
        val item: SAFSetupModule.Result.PathAccess,
    ) : SetupEvents

    data class SafWrongPathError(
        val exception: Exception
    ) : SetupEvents

    data class RuntimePermissionRequests(
        val item: Permission,
    ) : SetupEvents

    data class SpecialPermissionRequest(
        val item: Permission,
        val intent: Intent,
        val fallbackIntent: Intent?,
    ) : SetupEvents

    data class ConfigureAccessibilityService(
        val item: AutomationSetupModule.Result,
    ) : SetupEvents

    data class ShowOurDetailsPage(
        val intent: Intent,
    ) : SetupEvents

    data object SetupComplete : SetupEvents
}
