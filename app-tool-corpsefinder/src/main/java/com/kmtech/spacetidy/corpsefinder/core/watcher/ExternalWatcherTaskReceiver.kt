package com.kmtech.spacetidy.corpsefinder.core.watcher

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import dagger.hilt.android.AndroidEntryPoint
import com.kmtech.spacetidy.common.coroutine.AppScope
import com.kmtech.spacetidy.common.debug.Bugs
import com.kmtech.spacetidy.common.debug.logging.Logging.Priority.ERROR
import com.kmtech.spacetidy.common.debug.logging.Logging.Priority.INFO
import com.kmtech.spacetidy.common.debug.logging.Logging.Priority.WARN
import com.kmtech.spacetidy.common.debug.logging.asLog
import com.kmtech.spacetidy.common.debug.logging.log
import com.kmtech.spacetidy.common.debug.logging.logTag
import com.kmtech.spacetidy.corpsefinder.core.CorpseFinderSettings
import com.kmtech.spacetidy.corpsefinder.core.tasks.UninstallWatcherTask
import com.kmtech.spacetidy.main.core.taskmanager.TaskSubmitter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class ExternalWatcherTaskReceiver : BroadcastReceiver() {

    @Inject @AppScope lateinit var appScope: CoroutineScope
    @Inject lateinit var taskSubmitter: TaskSubmitter
    @Inject lateinit var corpseFinderSettings: CorpseFinderSettings
    @Inject lateinit var watcherNotifications: WatcherNotifications

    override fun onReceive(context: Context, intent: Intent) {
        log(TAG) { "onReceive($context,$intent)" }
        if (intent.action != TASK_INTENT) {
            log(TAG, ERROR) { "Unknown intent: $intent" }
            return
        }

        @Suppress("DEPRECATION")
        val externalTask = intent.getParcelableExtra<ExternalWatcherTask>(EXTRA_TASK)

        if (externalTask == null) {
            log(TAG, WARN) { "Task was NULL: $intent ($context)" }
            return
        } else {
            log(TAG, INFO) { "Received task is $externalTask" }
        }

        val asyncPi = goAsync()

        Bugs.leaveBreadCrumb("Watcher task event")

        appScope.launch {
            watcherNotifications.clearNotifications()

            val internalTask = when (externalTask) {
                is ExternalWatcherTask.Delete -> UninstallWatcherTask(
                    target = externalTask.target,
                    autoDelete = true
                )
            }

            try {
                log(TAG) { "Submitting task: $internalTask" }
                taskSubmitter.submit(internalTask, notifyOnFinish = false)
            } catch (e: Exception) {
                log(TAG, ERROR) { "Uninstall task ($internalTask) failed: ${e.asLog()}" }
            }
        }

        appScope.launch {
            delay(3000)
            log(TAG) { "Finished watcher trigger" }
            asyncPi.finish()
        }
    }

    companion object {
        const val EXTRA_TASK = "corpsefinder.watcher.uninstall.task"
        const val TASK_INTENT = "corpsefinder.watcher.uninstall.intent.NEW_TASK"
        internal val TAG = logTag("CorpseFinder", "Watcher", "Task", "Receiver")
    }
}
