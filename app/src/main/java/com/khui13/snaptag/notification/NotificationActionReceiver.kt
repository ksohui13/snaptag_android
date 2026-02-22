package com.khui13.snaptag.notification

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.khui13.snaptag.domain.model.Screenshot
import com.khui13.snaptag.domain.usecase.screenshot.SaveScreenshotUseCase
import com.khui13.snaptag.domain.usecase.screenshot.SaveUnclassifiedScreenshotUseCase
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

const val ACTION_FAVORITE_TAG = "com.khui13.snaptag.ACTION_FAVORITE_TAG"
const val ACTION_ADD_TAG = "com.khui13.snaptag.ACTION_ADD_TAG"
const val ACTION_SAVE_UNTAGGED = "com.khui13.snaptag.ACTION_SAVE_UNTAGGED"
const val EXTRA_SCREENSHOT_URI = "screenshot_uri"
const val EXTRA_TAG_NAME = "tag_name"

@AndroidEntryPoint
class NotificationActionReceiver : BroadcastReceiver() {

    @Inject lateinit var saveScreenshotUseCase: SaveScreenshotUseCase
    @Inject lateinit var saveUnclassifiedScreenshotUseCase: SaveUnclassifiedScreenshotUseCase

    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        val screenshotUri = intent.getStringExtra(EXTRA_SCREENSHOT_URI) ?: run {
            pendingResult.finish()
            return
        }
        val action = intent.action ?: run {
            pendingResult.finish()
            return
        }
        CoroutineScope(Dispatchers.IO + SupervisorJob()).launch {
            try {
                val now = System.currentTimeMillis()
                val screenshot = Screenshot(0, screenshotUri, "", now, now, emptyList())
                when (action) {
                    ACTION_FAVORITE_TAG -> {
                        val tagName = intent.getStringExtra(EXTRA_TAG_NAME)
                        if (!tagName.isNullOrBlank()) {
                            saveScreenshotUseCase(screenshot.copy(tags = listOf(tagName)))
                        }
                    }
                    ACTION_SAVE_UNTAGGED -> saveUnclassifiedScreenshotUseCase(screenshot)
                    ACTION_ADD_TAG -> {
                        val openIntent = Intent(context, com.khui13.snaptag.MainActivity::class.java).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            putExtra(EXTRA_SCREENSHOT_URI, screenshotUri)
                        }
                        context.startActivity(openIntent)
                    }
                }
                (context.getSystemService(Context.NOTIFICATION_SERVICE) as? android.app.NotificationManager)?.cancel(NOTIFICATION_ID_TAGGING)
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        fun pendingIntent(context: Context, screenshotUri: String, tagName: String): PendingIntent {
            return PendingIntent.getBroadcast(
                context,
                tagName.hashCode(),
                Intent(context, NotificationActionReceiver::class.java).apply {
                    action = ACTION_FAVORITE_TAG
                    putExtra(EXTRA_SCREENSHOT_URI, screenshotUri)
                    putExtra(EXTRA_TAG_NAME, tagName)
                },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }

        fun pendingIntentAddTag(context: Context, screenshotUri: String): PendingIntent {
            return PendingIntent.getBroadcast(
                context,
                1,
                Intent(context, NotificationActionReceiver::class.java).apply {
                    action = ACTION_ADD_TAG
                    putExtra(EXTRA_SCREENSHOT_URI, screenshotUri)
                },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }

        fun pendingIntentSaveUntagged(context: Context, screenshotUri: String): PendingIntent {
            return PendingIntent.getBroadcast(
                context,
                2,
                Intent(context, NotificationActionReceiver::class.java).apply {
                    action = ACTION_SAVE_UNTAGGED
                    putExtra(EXTRA_SCREENSHOT_URI, screenshotUri)
                },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }
    }
}
