package com.kmtech.spacetidy.automation.core.errors

import android.os.Build
import com.kmtech.spacetidy.automation.R
import com.kmtech.spacetidy.common.BuildConfigWrap
import com.kmtech.spacetidy.common.WebpageTool
import com.kmtech.spacetidy.common.ca.CaString
import com.kmtech.spacetidy.common.ca.caString
import com.kmtech.spacetidy.common.ca.toCaString
import com.kmtech.spacetidy.common.error.HasLocalizedError
import com.kmtech.spacetidy.common.error.LocalizedError
import com.kmtech.spacetidy.setup.SetupModule
import com.kmtech.spacetidy.setup.SetupRoute
import com.kmtech.spacetidy.setup.SetupScreenOptions

open class AutomationCompatibilityException(
    override val message: String = "SD Maid couldn’t figure out the screen layout. If this keeps happening, your language or setup might not be fully supported. Check for updates or reach out to me so I can fix it.",
    private val additionalHint: CaString? = null,
    val suggestAdbSetup: Boolean = false,
) : AutomationException(), HasLocalizedError {

    override fun getLocalizedError(): LocalizedError = LocalizedError(
        throwable = this,
        label = R.string.automation_error_compatibility_title.toCaString(),
        description = caString {
            val sb = StringBuilder()
            sb.append(getString(R.string.automation_error_compatibility_body))
            additionalHint?.let { hint ->
                sb.append("\n\n")
                sb.append(hint.get(this))
            }
            if (suggestAdbSetup) {
                sb.append("\n\n")
                sb.append(getString(R.string.automation_error_compatibility_adb_hint))
            }
            sb.append("\n\n\n")
            sb.append(
                """
                    ${getString(com.kmtech.spacetidy.common.R.string.general_information_for_the_developer)}:
                    v${BuildConfigWrap.VERSION_NAME} (${BuildConfigWrap.VERSION_CODE}) ${BuildConfigWrap.FLAVOR} [${BuildConfigWrap.BUILD_TYPE}]
                    ${Build.FINGERPRINT}
                """.trimIndent()
            )
            sb.toString()
        },
        fixActionLabel = com.kmtech.spacetidy.common.R.string.setup_title.toCaString().takeIf { suggestAdbSetup },
        fixActionRoute = SetupRoute(
            options = SetupScreenOptions(
                showCompleted = true,
                typeFilter = setOf(SetupModule.Type.SHIZUKU),
            ),
        ).takeIf { suggestAdbSetup },
        infoActionLabel = com.kmtech.spacetidy.common.R.string.general_error_report_bug_action.toCaString(),
        infoAction = { WebpageTool.open(it, "https://sdmse.darken.eu/bugs") }
    )

}
