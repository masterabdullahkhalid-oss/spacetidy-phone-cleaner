package com.kmtech.spacetidy.appcleaner.core.automation.specs.oneui

import dagger.Binds
import dagger.Module
import dagger.Reusable
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import com.kmtech.spacetidy.appcleaner.R
import com.kmtech.spacetidy.appcleaner.core.automation.specs.AppCleanerSpecGenerator
import com.kmtech.spacetidy.appcleaner.core.automation.specs.StorageEntryFinder
import com.kmtech.spacetidy.appcleaner.core.automation.specs.clickClearCache
import com.kmtech.spacetidy.automation.core.common.stepper.AutomationStep
import com.kmtech.spacetidy.automation.core.common.stepper.Stepper
import com.kmtech.spacetidy.automation.core.common.stepper.findClickableParent
import com.kmtech.spacetidy.automation.core.common.stepper.findNodeByLabel
import com.kmtech.spacetidy.automation.core.specs.AutomationExplorer
import com.kmtech.spacetidy.automation.core.specs.AutomationSpec
import com.kmtech.spacetidy.automation.core.specs.defaultFindAndClick
import com.kmtech.spacetidy.automation.core.specs.defaultNodeRecovery
import com.kmtech.spacetidy.automation.core.specs.windowCheckDefaultSettings
import com.kmtech.spacetidy.automation.core.specs.windowLauncherDefaultSettings
import com.kmtech.spacetidy.common.ca.toCaString
import com.kmtech.spacetidy.common.debug.Bugs
import com.kmtech.spacetidy.common.debug.logging.Logging.Priority.INFO
import com.kmtech.spacetidy.common.debug.logging.log
import com.kmtech.spacetidy.common.debug.logging.logTag
import com.kmtech.spacetidy.common.debug.toVisualStrings
import com.kmtech.spacetidy.common.device.DeviceDetective
import com.kmtech.spacetidy.common.device.RomType
import com.kmtech.spacetidy.common.funnel.IPCFunnel
import com.kmtech.spacetidy.common.pkgs.features.Installed
import com.kmtech.spacetidy.common.pkgs.toPkgId
import com.kmtech.spacetidy.common.progress.withProgress
import com.kmtech.spacetidy.common.device.RomTypeProvider
import javax.inject.Inject

@Reusable
class OneUISpecs @Inject constructor(
    private val ipcFunnel: IPCFunnel,
    private val deviceDetective: DeviceDetective,
    private val oneUILabels: OneUILabels,
    private val storageEntryFinder: StorageEntryFinder,
    private val romTypeProvider: RomTypeProvider,
    private val stepper: Stepper,
) : AppCleanerSpecGenerator {

    override val tag: String = TAG

    override suspend fun isResponsible(pkg: Installed): Boolean {
        val romType = romTypeProvider.getRomType()
        if (romType == RomType.ONEUI) return true
        if (romType != RomType.AUTO) return false

        return deviceDetective.getROMType() == RomType.ONEUI
    }

    override suspend fun getClearCache(pkg: Installed): AutomationSpec = object : AutomationSpec.Explorer {
        override val tag: String = TAG
        override suspend fun createPlan(): suspend AutomationExplorer.Context.() -> Unit = {
            mainPlan(pkg)
        }
    }

    private val mainPlan: suspend AutomationExplorer.Context.(Installed) -> Unit = plan@{ pkg ->
        log(TAG, INFO) { "Executing plan for ${pkg.installId} with context $this" }

        run {
            val storageEntryLabels =
                oneUILabels.getStorageEntryDynamic(this) + oneUILabels.getStorageEntryLabels(this)
            log(TAG) { "storageEntryLabels=${storageEntryLabels.toVisualStrings()}" }

            val antiLabels =
                oneUILabels.getMobileDataAntiDynamic(this) + oneUILabels.getMobileDataAntiLabels(this)
            log(TAG) { "antiLabels=${antiLabels.toVisualStrings()}" }

            val storageFinder = storageEntryFinder.storageFinderAOSP(storageEntryLabels, pkg, antiLabels)

            val step = AutomationStep(
                source = TAG,
                descriptionInternal = "Storage entry for $pkg",
                label = R.string.appcleaner_automation_progress_find_storage.toCaString(storageEntryLabels),
                windowLaunch = windowLauncherDefaultSettings(pkg),
                windowCheck = windowCheckDefaultSettings(SETTINGS_PKG, ipcFunnel, pkg),
                nodeRecovery = defaultNodeRecovery(pkg),
                nodeAction = defaultFindAndClick(finder = storageFinder),
            )
            stepper.withProgress(this) { process(this@plan, step) }
        }

        run {
            val clearCacheButtonLabels =
                oneUILabels.getClearCacheDynamic(this) + oneUILabels.getClearCacheLabels(this)
            log(TAG) { "clearCacheButtonLabels=${clearCacheButtonLabels.toVisualStrings()}" }

            val step = AutomationStep(
                source = TAG,
                descriptionInternal = "Clear cache for $pkg",
                label = R.string.appcleaner_automation_progress_find_clear_cache.toCaString(clearCacheButtonLabels),
                windowCheck = windowCheckDefaultSettings(SETTINGS_PKG, ipcFunnel, pkg),
                nodeAction = action@{
                    var target = findNodeByLabel(clearCacheButtonLabels) ?: return@action false

                    // On older One UI: text is on the button itself (clickable)
                    // On One UI 8.5+: text is nested, need to find clickable parent
                    if (!target.isClickable) {
                        log(TAG) { "Clear cache element not clickable, finding parent: $target" }
                        target = findClickableParent(node = target) ?: return@action false
                    }

                    clickClearCache(isDryRun = Bugs.isDryRun, pkg = pkg, node = target)
                },
            )
            stepper.withProgress(this) { process(this@plan, step) }
        }
    }

    @Module @InstallIn(SingletonComponent::class)
    abstract class DIM {
        @Binds @IntoSet abstract fun mod(mod: OneUISpecs): AppCleanerSpecGenerator
    }

    companion object {
        val SETTINGS_PKG = "com.android.settings".toPkgId()

        private val TAG: String = logTag("AppCleaner", "Automation", "OneUI", "Specs")
    }

}
