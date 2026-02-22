package com.khui13.snaptag.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.ExistingWorkPolicy
import androidx.work.workDataOf
import com.khui13.snaptag.notification.NOTIFICATION_ID_TAGGING
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

class NotificationDismissWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result = withContext(Dispatchers.Main) {
        val notificationId = inputData.getInt(KEY_NOTIFICATION_ID, NOTIFICATION_ID_TAGGING)
        (applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as? android.app.NotificationManager)?.cancel(notificationId)
        Result.success()
    }

    companion object {
        private const val KEY_NOTIFICATION_ID = "notificationId"
        private const val WORK_NAME = "dismiss_tagging_notification"

        fun enqueue(context: Context, notificationId: Int, delaySeconds: Long) {
            val request = OneTimeWorkRequestBuilder<NotificationDismissWorker>()
                .setInitialDelay(delaySeconds, TimeUnit.SECONDS)
                .setInputData(workDataOf(KEY_NOTIFICATION_ID to notificationId))
                .build()
            WorkManager.getInstance(context).enqueueUniqueWork(
                WORK_NAME,
                ExistingWorkPolicy.REPLACE,
                request
            )
        }
    }
}
