package com.khui13.snaptag.notification

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import com.khui13.snaptag.MainActivity
import com.khui13.snaptag.R
import com.khui13.snaptag.domain.model.Tag
import com.khui13.snaptag.worker.NotificationDismissWorker
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

const val CHANNEL_ID_SERVICE = "screenshot_detection_service"
const val CHANNEL_ID_TAGGING = "tagging"
const val NOTIFICATION_ID_TAGGING = 1002

@Singleton
class SnapTagNotificationManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    fun createChannels() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        notificationManager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_ID_SERVICE,
                context.getString(R.string.channel_service_name),
                NotificationManager.IMPORTANCE_LOW
            ).apply { setShowBadge(false) }
        )
        notificationManager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_ID_TAGGING,
                context.getString(R.string.channel_tagging_name),
                NotificationManager.IMPORTANCE_HIGH
            )
        )
    }

    fun buildForegroundServiceNotification(): Notification {
        createChannels()
        return NotificationCompat.Builder(context, CHANNEL_ID_SERVICE)
            .setContentTitle(context.getString(R.string.notification_service_title))
            .setSmallIcon(android.R.drawable.ic_menu_camera)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    fun showTaggingNotification(screenshotUri: String, favoriteTags: List<Tag>, dismissSeconds: Int = 30) {
        createChannels()
        val remoteViews = android.widget.RemoteViews(context.packageName, R.layout.notification_tagging)
        remoteViews.setImageViewUri(R.id.notification_thumbnail, Uri.parse(screenshotUri))

        val tagButtonIds = listOf(R.id.notification_btn_tag1, R.id.notification_btn_tag2, R.id.notification_btn_tag3)
        favoriteTags.take(3).forEachIndexed { index, tag ->
            remoteViews.setViewVisibility(tagButtonIds[index], android.view.View.VISIBLE)
            remoteViews.setTextViewText(tagButtonIds[index], tag.name)
            remoteViews.setOnClickPendingIntent(
                tagButtonIds[index],
                NotificationActionReceiver.pendingIntent(context, screenshotUri, tag.name)
            )
        }
        for (i in favoriteTags.size until 3) {
            remoteViews.setViewVisibility(tagButtonIds[i], android.view.View.GONE)
        }

        remoteViews.setOnClickPendingIntent(
            R.id.notification_btn_add_tag,
            NotificationActionReceiver.pendingIntentAddTag(context, screenshotUri)
        )
        remoteViews.setOnClickPendingIntent(
            R.id.notification_btn_untagged,
            NotificationActionReceiver.pendingIntentSaveUntagged(context, screenshotUri)
        )

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentIntent = PendingIntent.getActivity(
            context,
            0,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID_TAGGING)
            .setSmallIcon(android.R.drawable.ic_menu_camera)
            .setContentTitle(context.getString(R.string.notification_tagging_title))
            .setCustomBigContentView(remoteViews)
            .setContentIntent(contentIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()

        notificationManager.notify(NOTIFICATION_ID_TAGGING, notification)
        if (dismissSeconds > 0) {
            NotificationDismissWorker.enqueue(context, NOTIFICATION_ID_TAGGING, dismissSeconds.toLong())
        }
    }

    fun cancelTaggingNotification() {
        notificationManager.cancel(NOTIFICATION_ID_TAGGING)
    }
}
