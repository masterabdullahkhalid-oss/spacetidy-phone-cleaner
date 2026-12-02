package com.kmtech.spacetidy.appcontrol.core.forcestop

import dagger.Reusable
import com.kmtech.spacetidy.appcontrol.core.AppInfo
import com.kmtech.spacetidy.automation.core.AutomationSubmitter
import com.kmtech.spacetidy.automation.core.ForceStopAutomationTask
import com.kmtech.spacetidy.common.R
import com.kmtech.spacetidy.common.adb.AdbManager
import com.kmtech.spacetidy.common.adb.canUseAdbNow
import com.kmtech.spacetidy.common.ca.toCaString
import com.kmtech.spacetidy.common.coroutine.AppScope
import com.kmtech.spacetidy.common.coroutine.DispatcherProvider
import com.kmtech.spacetidy.common.debug.logging.Logging.Priority.ERROR
import com.kmtech.spacetidy.common.debug.logging.Logging.Priority.INFO
import com.kmtech.spacetidy.common.debug.logging.Logging.Priority.WARN
import com.kmtech.spacetidy.common.debug.logging.asLog
import com.kmtech.spacetidy.common.debug.logging.log
import com.kmtech.spacetidy.common.debug.logging.logTag
import com.kmtech.spacetidy.common.flow.throttleLatest
import com.kmtech.spacetidy.common.pkgs.features.InstallId
import com.kmtech.spacetidy.common.pkgs.pkgops.PkgOps
import com.kmtech.spacetidy.common.progress.Progress
import com.kmtech.spacetidy.common.progress.increaseProgress
import com.kmtech.spacetidy.common.progress.updateProgressCount
import com.kmtech.spacetidy.common.progress.updateProgressPrimary
import com.kmtech.spacetidy.common.root.RootManager
import com.kmtech.spacetidy.common.root.canUseRootNow
import com.kmtech.spacetidy.common.sharedresource.HasSharedResource
import com.kmtech.spacetidy.common.sharedresource.SharedResource
import com.kmtech.spacetidy.common.sharedresource.adoptChildResource
import com.kmtech.spacetidy.setup.SetupModule
import com.kmtech.spacetidy.setup.SetupBinding
import com.kmtech.spacetidy.setup.isComplete
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.plus
import javax.inject.Inject

@Reusable
class ForceStopper @Inject constructor(
    @AppScope private val appScope: CoroutineScope,
    dispatcherProvider: DispatcherProvider,
    private val pkgOps: PkgOps,
    private val automation: AutomationSubmitter,
    private val adbManager: AdbManager,
    private val rootManager: RootManager,
    @SetupBinding(SetupModule.Type.AUTOMATION) private val automationSetupModule: SetupModule,
) : HasSharedResource<Any>, Progress.Host, Progress.Client {

    private val progressPub = MutableStateFlow<Progress.Data?>(
        Progress.Data(primary = R.string.general_progress_preparing.toCaString())
    )
    override val progress: Flow<Progress.Data?> = progressPub.throttleLatest(250)

    override fun updateProgress(update: (Progress.Data?) -> Progress.Data?) {
        progressPub.value = update(progressPub.value)
    }

    override val sharedResource = SharedResource.createKeepAlive(TAG, appScope + dispatcherProvider.IO)

    suspend fun forceStop(apps: List<AppInfo>, allowOffLimits: Boolean = false): Result {
        log(TAG, INFO) { "forceStop(${apps.size}, allowOffLimits=$allowOffLimits)" }
        adoptChildResource(pkgOps)


        val successful = mutableSetOf<InstallId>()
        val failed = mutableSetOf<InstallId>()

        val (offLimits, targets) = when {
            allowOffLimits -> emptyList<AppInfo>() to apps
            else -> apps.partition { ForceStopAutomationTask.OFF_LIMIT_PKGS.contains(it.installId.pkgId) }
        }
        offLimits.forEach {
            log(TAG, WARN) { "Skipping ${it.installId}: force-stopping it would break accessibility automation" }
            failed.add(it.installId)
        }
        if (targets.isEmpty()) {
            return Result(success = successful, failed = failed)
        }

        if (rootManager.canUseRootNow() || adbManager.canUseAdbNow()) {
            log(TAG) { "Using ROOT/ADB..." }
            updateProgressCount(Progress.Count.Percent(targets.size))
            targets.forEach {
                log(TAG) { "Force stopping ${it.installId} " }
                updateProgressPrimary { ctx ->
                    ctx.getString(R.string.general_progress_processing_x, it.label.get(ctx))
                }
                try {
                    pkgOps.forceStop(it.installId)
                    log(TAG, INFO) { "State successfully force stopped ${it.installId}" }
                    successful.add(it.installId)
                } catch (e: Exception) {
                    log(TAG, ERROR) { "Failed to force-stop $it: ${e.asLog()}" }
                    failed.add(it.installId)
                } finally {
                    increaseProgress()
                }
            }
        } else if (automationSetupModule.isComplete()) {
            log(TAG) { "Using Automation..." }
            val task = ForceStopAutomationTask(targets.map { it.installId }.toList(), allowOffLimits = allowOffLimits)
            val result = automation.submit(task) as ForceStopAutomationTask.Result
            successful.addAll(result.successful)
            failed.addAll(result.failed)
        } else {
            log(TAG, WARN) { "No method available for force-stopping apps" }
            failed.addAll(targets.map { it.installId })
        }

        return Result(
            success = successful,
            failed = failed,
        )
    }

    data class Result(
        val success: Set<InstallId>,
        val failed: Set<InstallId>,
    )

    companion object {
        private val TAG = logTag("AppControl", "ForceStopper")
    }
}