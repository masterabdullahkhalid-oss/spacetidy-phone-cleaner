package com.kmtech.spacetidy.common.adb.service

import android.content.Context
import androidx.annotation.Keep
import dagger.Lazy
import dagger.hilt.android.qualifiers.ApplicationContext
import eu.darken.flowshell.core.cmd.FlowCmd
import eu.darken.flowshell.core.cmd.execute
import com.kmtech.spacetidy.common.adb.AdbServiceConnection
import com.kmtech.spacetidy.common.debug.logging.Logging.Priority.INFO
import com.kmtech.spacetidy.common.debug.logging.log
import com.kmtech.spacetidy.common.debug.logging.logTag
import com.kmtech.spacetidy.common.files.local.ipc.FileOpsConnection
import com.kmtech.spacetidy.common.files.local.ipc.FileOpsHost
import com.kmtech.spacetidy.common.pkgs.pkgops.ipc.PkgOpsConnection
import com.kmtech.spacetidy.common.pkgs.pkgops.ipc.PkgOpsHost
import com.kmtech.spacetidy.common.shell.ipc.ShellOpsConnection
import com.kmtech.spacetidy.common.shell.ipc.ShellOpsHost
import kotlinx.coroutines.runBlocking
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
@Keep
class AdbServiceHost @Inject constructor(
    @ApplicationContext private val context: Context,
    private val fileOpsHost: Lazy<FileOpsHost>,
    private val pkgOpsHost: Lazy<PkgOpsHost>,
    private val shellOpsHost: Lazy<ShellOpsHost>,
) : AdbServiceConnection.Stub() {

    init {
        log(TAG, INFO) { "init()" }
    }

    override fun checkBase(): String {
        val sb = StringBuilder()
        sb.append("Our pkg: ${context.packageName}\n")
        val ids = runBlocking { FlowCmd("id").execute() }
        sb.append("Shell ids are: ${ids.merged}\n")
        val result = sb.toString()
        log(TAG) { "checkBase(): $result" }
        return result
    }

    override fun getFileOps(): FileOpsConnection = fileOpsHost.get()

    override fun getPkgOps(): PkgOpsConnection = pkgOpsHost.get()

    override fun getShellOps(): ShellOpsConnection = shellOpsHost.get()

    companion object {
        private val TAG = logTag("ADB", "Service", "Host")
    }
}