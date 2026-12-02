package com.kmtech.spacetidy.common.error

import androidx.annotation.StringRes
import com.kmtech.spacetidy.R
import com.kmtech.spacetidy.common.ca.caString
import com.kmtech.spacetidy.common.ca.toCaString
import com.kmtech.spacetidy.common.files.WriteException
import com.kmtech.spacetidy.common.navigation.routes.UpgradeRoute
import com.kmtech.spacetidy.common.upgrade.UpgradeRequiredException
import com.kmtech.spacetidy.exclusion.ui.PathExclusionEditorRoute
import com.kmtech.spacetidy.exclusion.ui.editor.path.PathExclusionEditorOptions
import com.kmtech.spacetidy.setup.IncompleteSetupException
import com.kmtech.spacetidy.setup.SetupModule
import com.kmtech.spacetidy.setup.SetupRoute
import com.kmtech.spacetidy.setup.SetupScreenOptions

@get:StringRes
private val SetupModule.Type.labelRes: Int
    get() = when (this) {
        SetupModule.Type.USAGE_STATS -> R.string.setup_usagestats_title
        SetupModule.Type.AUTOMATION -> R.string.setup_acs_card_title
        SetupModule.Type.SHIZUKU -> R.string.setup_shizuku_card_title
        SetupModule.Type.ROOT -> R.string.setup_root_card_title
        SetupModule.Type.NOTIFICATION -> R.string.setup_notification_title
        SetupModule.Type.SAF -> R.string.setup_saf_card_title
        SetupModule.Type.STORAGE -> R.string.setup_manage_storage_card_title
        SetupModule.Type.INVENTORY -> R.string.setup_inventory_card_title
    }

private fun IncompleteSetupException.toLocalizedError(): LocalizedError = LocalizedError(
    throwable = this,
    label = R.string.general_error_setup_require_label.toCaString(),
    description = caString { ctx ->
        """
            ${ctx.getString(R.string.general_error_setup_require_msg)}

            ${setupTypes.joinToString(",") { "'${ctx.getString(it.labelRes)}'" }}
        """.trimIndent()
    },
    fixActionLabel = com.kmtech.spacetidy.common.R.string.setup_title.toCaString(),
    // Not an onboarding flow: leaving the setup screen must return to the screen that
    // raised the error, not wipe the back stack and land on the dashboard.
    fixActionRoute = SetupRoute(
        options = SetupScreenOptions(typeFilter = setupTypes),
    ),
)

fun installErrorDialogCustomizer() {
    errorDialogCustomizer = { error, activity ->
        when {
            error is UpgradeRequiredException -> error.getLocalizedError().copy(
                fixActionLabel = com.kmtech.spacetidy.common.R.string.general_upgrade_action.toCaString(),
                fixActionRoute = UpgradeRoute(),
            )

            error is IncompleteSetupException -> error.toLocalizedError()
            error is WriteException && error.path != null -> {
                error.localized(activity).copy(
                    infoActionLabel = com.kmtech.spacetidy.common.exclusion.R.string.exclusion_create_action.toCaString(),
                    infoActionRoute = PathExclusionEditorRoute(
                        initial = PathExclusionEditorOptions(targetPath = error.path!!),
                    ),
                )
            }

            else -> null
        }
    }
}
