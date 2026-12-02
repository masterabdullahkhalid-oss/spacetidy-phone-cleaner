@file:Suppress("UnusedReceiverParameter")

package com.kmtech.spacetidy.appcleaner.core.automation.specs

import com.kmtech.spacetidy.appcleaner.core.automation.errors.LockedAppCacheException
import com.kmtech.spacetidy.automation.core.common.ACSNodeInfo
import com.kmtech.spacetidy.automation.core.common.crawl
import com.kmtech.spacetidy.automation.core.common.getRoot
import com.kmtech.spacetidy.automation.core.common.isClickyButton
import com.kmtech.spacetidy.automation.core.common.stepper.StepContext
import com.kmtech.spacetidy.automation.core.common.stepper.clickNormal
import com.kmtech.spacetidy.automation.core.common.stepper.findNode
import com.kmtech.spacetidy.automation.core.errors.DisabledTargetException
import com.kmtech.spacetidy.automation.core.specs.SpecGenerator
import com.kmtech.spacetidy.common.debug.logging.Logging.Priority.VERBOSE
import com.kmtech.spacetidy.common.debug.logging.Logging.Priority.WARN
import com.kmtech.spacetidy.common.debug.logging.asLog
import com.kmtech.spacetidy.common.debug.logging.log
import com.kmtech.spacetidy.common.hasApiLevel
import com.kmtech.spacetidy.common.pkgs.features.Installed
import com.kmtech.spacetidy.common.pkgs.isSystemApp
import kotlinx.coroutines.delay

fun SpecGenerator.defaultFindAndClickClearCache(
    isDryRun: Boolean,
    pkg: Installed,
    predicate: suspend (ACSNodeInfo) -> Boolean,
): suspend StepContext.() -> Boolean = scope@{
    val target = findNode(predicate) ?: return@scope false
    log(tag, VERBOSE) { "Clicking on $target for $pkg:" }
    clickClearCache(isDryRun = isDryRun, pkg = pkg, node = target)
}

suspend fun StepContext.clickClearCache(
    isDryRun: Boolean,
    pkg: Installed,
    node: ACSNodeInfo,
): Boolean {
    return try {
        clickNormal(isDryRun = isDryRun, node)
    } catch (e: DisabledTargetException) {
        log(tag) { "Can't click on the clear cache button because it was disabled, but why... $e" }

        // https://github.com/d4rken-org/sdmaid-se/issues/1889
        // On some ROMs (OxygenOS, ColorOS, RealmeUI), when cache is 0 bytes, the button is
        // both not clickable AND not enabled (visually greyed out). This is different from
        // the size-calculation scenario where buttons are clickable but temporarily disabled.
        val isZeroCacheButton = node.className == "android.widget.Button" && !node.isClickable && !node.isEnabled
        if (isZeroCacheButton) {
            log(tag, WARN) { "Clear cache button is not clickable and disabled, likely 0 bytes cache." }
            return true
        }

        val allButtonsAreDisabled = try {
            node.getRoot(maxNesting = 4).crawl().map { it.node }.all { !it.isClickyButton() || !it.isEnabled }
        } catch (e: Exception) {
            log(tag, WARN) { "Error while trying to determine why the clear cache button is not enabled: ${e.asLog()}" }
            false
        }

        when {
            hasApiLevel(30) && pkg.isSystemApp -> {
                // https://github.com/d4rken-org/sdmaid-se/issues/1178
                log(tag, WARN) { "Locked system app, can't click clear cache for ${pkg.installId}" }
                throw LockedAppCacheException("Locked system app, can't clear cache: ${pkg.installId}")
            }

            allButtonsAreDisabled -> {
                // https://github.com/d4rken/sdmaid-public/issues/3121
                log(tag, WARN) { "Clear cache button disabled (others are too), assuming size calculation " }
                val sleepTime = 250L * (stepAttempts + 1)
                log(tag) { "Sleeping for $sleepTime to wait for calculation." }
                delay(sleepTime)
                false
            }

            else -> {
                // https://github.com/d4rken/sdmaid-public/issues/2517
                log(tag, WARN) { "Only clear cache was disabled, assuming stale infos, counting as success." }
                true
            }
        }
    }
}