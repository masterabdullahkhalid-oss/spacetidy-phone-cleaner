package com.kmtech.spacetidy.appcontrol.core.automation.specs.oneui

import dagger.Binds
import dagger.Module
import dagger.Reusable
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import com.kmtech.spacetidy.appcontrol.core.automation.specs.AppControlSpecGenerator
import com.kmtech.spacetidy.automation.core.common.crawl
import com.kmtech.spacetidy.automation.core.common.isClickyButton
import com.kmtech.spacetidy.automation.core.common.pkgId
import com.kmtech.spacetidy.automation.core.common.stepper.AutomationStep
import com.kmtech.spacetidy.automation.core.common.stepper.StepContext
import com.kmtech.spacetidy.automation.core.common.stepper.Stepper
import com.kmtech.spacetidy.automation.core.common.stepper.clickNormal
import com.kmtech.spacetidy.automation.core.common.stepper.findClickableParent
import com.kmtech.spacetidy.automation.core.common.stepper.findNode
import com.kmtech.spacetidy.automation.core.common.textMatchesAny
import com.kmtech.spacetidy.automation.core.specs.AutomationExplorer
import com.kmtech.spacetidy.automation.core.specs.AutomationSpec
import com.kmtech.spacetidy.automation.core.specs.defaultNodeRecovery
import com.kmtech.spacetidy.automation.core.specs.windowCheck
import com.kmtech.spacetidy.automation.core.specs.windowCheckDefaultSettings
import com.kmtech.spacetidy.automation.core.specs.windowLauncherDefaultSettings
import com.kmtech.spacetidy.common.ca.toCaString
import com.kmtech.spacetidy.common.datastore.value
import com.kmtech.spacetidy.common.debug.Bugs
import com.kmtech.spacetidy.common.debug.logging.Logging.Priority.INFO
import com.kmtech.spacetidy.common.debug.logging.log
import com.kmtech.spacetidy.common.debug.logging.logTag
import com.kmtech.spacetidy.common.device.DeviceDetective
import com.kmtech.spacetidy.common.device.RomType
import com.kmtech.spacetidy.common.funnel.IPCFunnel
import com.kmtech.spacetidy.common.pkgs.features.Installed
import com.kmtech.spacetidy.common.pkgs.toPkgId
import com.kmtech.spacetidy.common.progress.withProgress
import com.kmtech.spacetidy.main.core.GeneralSettings
import javax.inject.Inject

@Reusable
class OneUISpecs @Inject constructor(
    private val ipcFunnel: IPCFunnel,
    private val deviceDetective: DeviceDetective,
    private val oneUILabels: OneUILabels,
    private val generalSettings: GeneralSettings,
    private val stepper: Stepper,
) : AppControlSpecGenerator {

    override val tag: String = TAG

    override suspend fun isResponsible(pkg: Installed): Boolean {
        val romType = generalSettings.romTypeDetection.value()
        if (romType == RomType.ONEUI) return true
        if (romType != RomType.AUTO) return false

        return deviceDetective.getROMType() == RomType.ONEUI
    }

    override suspend fun getForceStop(pkg: Installed): AutomationSpec = object : AutomationSpec.Explorer {
        override val tag: String = TAG
        override suspend fun createPlan(): suspend AutomationExplorer.Context.() -> Unit = {
            mainPlan(pkg)
        }
    }

    override suspend fun getArchive(pkg: Installed): AutomationSpec {
        throw UnsupportedOperationException("Archive automation not yet supported on OneUI")
    }

    override suspend fun getRestore(pkg: Installed): AutomationSpec {
        throw UnsupportedOperationException("Restore automation not yet supported on OneUI")
    }

    private val mainPlan: suspend AutomationExplorer.Context.(Installed) -> Unit = plan@{ pkg ->
        log(TAG, INFO) { "Executing plan for ${pkg.installId} with context $this" }

        val forceStopLabels = oneUILabels.getForceStopButtonDynamic(this)
        var wasDisabled = false

        run {
            val action: suspend StepContext.() -> Boolean = action@{
                val target = findNode { it.textMatchesAny(forceStopLabels) } ?: return@action false
                val mapped = findClickableParent(includeSelf = true, node = target) ?: return@action false
                if (mapped.isEnabled) {
                    clickNormal(node = mapped)
                } else {
                    wasDisabled = true
                    true
                }
            }

            val step = AutomationStep(
                source = TAG,
                descriptionInternal = "Force stop button for $pkg",
                label = com.kmtech.spacetidy.appcontrol.R.string.appcontrol_automation_progress_find_force_stop.toCaString(forceStopLabels),
                windowLaunch = windowLauncherDefaultSettings(pkg),
                windowCheck = windowCheckDefaultSettings(SETTINGS_PKG, ipcFunnel, pkg),
                nodeRecovery = defaultNodeRecovery(pkg),
                nodeAction = action,
            )
            stepper.withProgress(this) { process(this@plan, step) }
        }

        if (wasDisabled) {
            log(TAG) { "Force stop button was disabled, app is already stopped." }
            return@plan
        }

        run {
            val titleLbl = oneUILabels.getForceStopDialogTitleDynamic(this) + forceStopLabels.map { "$it?" }
            val okLbl = oneUILabels.getForceStopDialogOkDynamic(this)
            val cancelLbl = oneUILabels.getForceStopDialogCancelDynamic(this)

            val windowCheck = windowCheck { _, root ->
                if (root.pkgId != SETTINGS_PKG) return@windowCheck false
                root.crawl().map { it.node }.any { subNode -> subNode.textMatchesAny(titleLbl) }
            }

            val action: suspend StepContext.() -> Boolean = action@{
                // Require a clickable button: the dialog title carries the same "force stop" text
                // as the button (and appears first in crawl order), so matching on text alone
                // selects the non-clickable title and the step stalls.
                val target = findNode {
                    it.isClickyButton() && when (Bugs.isDryRun) {
                        true -> it.textMatchesAny(cancelLbl)
                        false -> it.textMatchesAny(okLbl + forceStopLabels)
                    }
                } ?: return@action false
                val mapped = findClickableParent(includeSelf = true, node = target) ?: return@action false
                clickNormal(node = mapped)
            }

            val step = AutomationStep(
                source = TAG,
                descriptionInternal = "Confirm force stop for $pkg",
                label = com.kmtech.spacetidy.automation.R.string.automation_progress_find_ok_confirmation.toCaString(titleLbl + okLbl + forceStopLabels),
                windowCheck = windowCheck,
                nodeAction = action,
            )
            stepper.withProgress(this) { process(this@plan, step) }
        }
    }

    @Module @InstallIn(SingletonComponent::class)
    abstract class DIM {
        @Binds @IntoSet abstract fun mod(mod: OneUISpecs): AppControlSpecGenerator
    }

    companion object {
        val SETTINGS_PKG = "com.android.settings".toPkgId()

        val TAG: String = logTag("AppControl", "Automation", "OneUI", "Specs")
    }

}
