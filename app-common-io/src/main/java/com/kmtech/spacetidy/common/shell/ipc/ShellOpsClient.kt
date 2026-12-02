package com.kmtech.spacetidy.common.shell.ipc

import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import com.kmtech.spacetidy.common.coroutine.DispatcherProvider
import com.kmtech.spacetidy.common.debug.logging.Logging.Priority.ERROR
import com.kmtech.spacetidy.common.debug.logging.asLog
import com.kmtech.spacetidy.common.debug.logging.log
import com.kmtech.spacetidy.common.debug.logging.logTag
import com.kmtech.spacetidy.common.ipc.IpcClientModule
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext

class ShellOpsClient @AssistedInject constructor(
    @Assisted private val connection: ShellOpsConnection,
    private val dispatcherProvider: DispatcherProvider,
) : IpcClientModule {

    suspend fun execute(cmd: ShellOpsCmd): ShellOpsResult = try {
        withContext(dispatcherProvider.IO) {
            connection.execute(cmd)
        }
    } catch (e: Exception) {
        throw e.refineException().also {
            log(TAG, ERROR) { "execute($cmd) failed: ${it.asLog()}" }
        }
    }

    fun executeStream(cmd: ShellOpsCmd): Flow<ShellOpsStreamEvent> = flow {
        val remote = connection.executeStream(cmd)
        remote.toShellOpsEventFlow().collect { event ->
            when (event) {
                is ShellOpsStreamEvent.Error -> throw Exception(event.message)
                else -> emit(event)
            }
        }
    }.catch { cause ->
        log(TAG, ERROR) { "executeStream($cmd) failed: ${cause.asLog()}" }
        throw cause.refineException()
    }.flowOn(dispatcherProvider.IO)

    @AssistedFactory
    interface Factory {
        fun create(connection: ShellOpsConnection): ShellOpsClient
    }

    companion object {
        val TAG = logTag("ShellOps", "Service", "Client")
    }
}
