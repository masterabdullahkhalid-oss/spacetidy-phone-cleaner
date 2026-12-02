package com.kmtech.spacetidy.appcontrol.core.archive

import dagger.Reusable
import com.kmtech.spacetidy.appcontrol.core.AppInfo
import com.kmtech.spacetidy.automation.core.AutomationSubmitter
import com.kmtech.spacetidy.common.adb.AdbManager
import com.kmtech.spacetidy.common.adb.canUseAdbNow
import com.kmtech.spacetidy.common.coroutine.AppScope
import com.kmtech.spacetidy.common.coroutine.DispatcherProvider
import com.kmtech.spacetidy.common.debug.logging.Logging.Priority.ERROR
import com.kmtech.spacetidy.common.debug.logging.Logging.Priority.INFO
import com.kmtech.spacetidy.common.debug.logging.Logging.Priority.VERBOSE
import com.kmtech.spacetidy.common.debug.logging.asLog
import com.kmtech.spacetidy.common.debug.logging.log
import com.kmtech.spacetidy.common.debug.logging.logTag
import com.kmtech.spacetidy.common.pkgs.PkgRepo
import com.kmtech.spacetidy.common.pkgs.isArchived
import com.kmtech.spacetidy.common.pkgs.pkgs
import com.kmtech.spacetidy.common.root.RootManager
import com.kmtech.spacetidy.common.root.canUseRootNow
import com.kmtech.spacetidy.common.sharedresource.HasSharedResource
import com.kmtech.spacetidy.common.sharedresource.SharedResource
import com.kmtech.spacetidy.common.sharedresource.adoptChildResource
import com.kmtech.spacetidy.common.shell.ShellOps
import com.kmtech.spacetidy.common.shell.ipc.ShellOpsCmd
import com.kmtech.spacetidy.common.user.UserManager2
import com.kmtech.spacetidy.setup.SetupModule
import com.kmtech.spacetidy.setup.SetupBinding
import com.kmtech.spacetidy.setup.isComplete
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.isActive
import kotlinx.coroutines.plus
import kotlinx.coroutines.withTimeout
import javax.inject.Inject

@Reusable
class Archiver @Inject constructor(
    @AppScope private val appScope: CoroutineScope,
    dispatcherProvider: DispatcherProvider,
    private val pkgRepo: PkgRepo,
    private val shellOps: ShellOps,
    private val rootManager: RootManager,
    private val adbManager: AdbManager,
    private val userManager2: UserManager2,
    private val archiveSupport: ArchiveSupport,
    private val automation: AutomationSubmitter,
    @SetupBinding(SetupModule.Type.AUTOMATION) private val automationSetupModule: SetupModule,
) : HasSharedResource<Any> {

    override val sharedResource = SharedResource.createKeepAlive(TAG, appScope + dispatcherProvider.IO)

    suspend fun archive(app: AppInfo) {
        log(TAG, VERBOSE) { "archive($app)" }

        if (!archiveSupport.isArchivingEnabled) {
            throw ArchiveException(
                message = "Archiving is not available on this device",
                installId = app.installId,
            )
        }

        val isCurrentUser = app.installId.userHandle == userManager2.currentUser().handle
        val userId = app.installId.userHandle.handleId
        val pkgName = app.installId.pkgId.name
        val shellCmd = ShellOpsCmd("pm archive --user $userId $pkgName")

        when {
            rootManager.canUseRootNow() -> {
                log(TAG) { "Using ROOT to archive ${app.installId}" }

                adoptChildResource(shellOps)
                val result = shellOps.execute(shellCmd, mode = ShellOps.Mode.ROOT)
                log(TAG) { "Archive command via ROOT result: $result" }
                if (!result.isSuccess) {
                    throw ArchiveException(
                        installId = app.installId,
                        cause = IllegalStateException(result.errors.joinToString()),
                    )
                }
            }

            adbManager.canUseAdbNow() -> {
                log(TAG) { "Using ADB to archive ${app.installId}" }

                adoptChildResource(shellOps)
                val result = shellOps.execute(shellCmd, mode = ShellOps.Mode.ADB)
                log(TAG) { "Archive command via ADB result: $result" }
                if (!result.isSuccess) {
                    throw ArchiveException(
                        installId = app.installId,
                        cause = IllegalStateException(result.errors.joinToString()),
                    )
                }
            }

            automationSetupModule.isComplete() -> {
                log(TAG) { "Using Automation to archive ${app.installId}" }
                val task = ArchiveAutomationTask(listOf(app.installId))
                val result = automation.submit(task) as ArchiveAutomationTask.Result
                result.failed[app.installId]?.let {
                    throw ArchiveException(
                        message = "Automation failed to archive app",
                        installId = app.installId,
                        cause = it,
                    )
                }
            }

            else -> {
                throw ArchiveException(
                    message = "Archiving requires Root, Shizuku, or Accessibility Service access",
                    installId = app.installId,
                )
            }
        }

        try {
            val timeoutSeconds = 60L
            log(TAG) { "Waiting for system archive process (timeout=$timeoutSeconds)" }

            // Wait until the app is archived (sourceDir becomes null)
            withTimeout(timeoutSeconds * 1000) {
                if (isCurrentUser) {
                    pkgRepo.pkgs().first { pkgs ->
                        pkgs.any { it.installId == app.installId && it.isArchived }
                    }
                } else {
                    delay(3000)

                    val getMatchingPackage = suspend {
                        pkgRepo.refresh()
                        pkgRepo.pkgs().first().firstOrNull {
                            it.installId == app.installId
                        }.also {
                            log(TAG) { "Refreshed archive state: $it, isArchived=${it?.isArchived}" }
                        }
                    }

                    var current = getMatchingPackage()

                    while (currentCoroutineContext().isActive && current?.isArchived != true) {
                        delay(3000)
                        current = getMatchingPackage()
                    }
                }
            }
            log(TAG, INFO) { "Successfully archived ${app.installId}" }
        } catch (e: Exception) {
            log(TAG, ERROR) { "Failed to verify archive for ${app.installId}: ${e.asLog()}" }
            throw ArchiveException(installId = app.installId, cause = e)
        }
    }

    companion object {
        private val TAG = logTag("AppControl", "Archiver")
    }
}
