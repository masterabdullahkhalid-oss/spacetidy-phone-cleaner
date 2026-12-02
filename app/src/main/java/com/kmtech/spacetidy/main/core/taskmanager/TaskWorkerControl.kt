package com.kmtech.spacetidy.main.core.taskmanager

import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.OutOfQuotaPolicy
import androidx.work.WorkManager
import com.kmtech.spacetidy.common.BuildConfigWrap
import com.kmtech.spacetidy.common.coroutine.DispatcherProvider
import com.kmtech.spacetidy.common.debug.logging.Logging.Priority.VERBOSE
import com.kmtech.spacetidy.common.debug.logging.log
import com.kmtech.spacetidy.common.debug.logging.logTag
import javax.inject.Inject
import javax.inject.Provider
import javax.inject.Singleton

@Singleton
class TaskWorkerControl @Inject constructor(
    // Resolved on use, not at construction: resolving WorkManager initializes it (Room database, trackers).
    private val workerManager: Provider<WorkManager>,
    private val dispatcherProvider: DispatcherProvider,
) {

    suspend fun startMonitor() {
        val workerData = Data.Builder().apply {

        }.build()
        log(TAG, VERBOSE) { "Worker data: $workerData" }

        val workRequest = OneTimeWorkRequestBuilder<TaskWorker>().apply {
            setInputData(workerData)
            setExpedited(OutOfQuotaPolicy.RUN_AS_NON_EXPEDITED_WORK_REQUEST)
        }.build()

        log(TAG, VERBOSE) { "Worker request: $workRequest" }

        val operation = workerManager.get().enqueueUniqueWork(
            "${BuildConfigWrap.APPLICATION_ID}.taskmanager.worker",
            ExistingWorkPolicy.KEEP,
            workRequest,
        )

        operation.result.get()
        log(TAG) { "Worker start request send." }
    }

    companion object {
        val TAG = logTag("TaskManager", "Worker", "Control")
    }
}