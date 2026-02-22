package com.khui13.snaptag.service

import android.app.Notification
import android.app.Service
import android.content.Intent
import android.database.ContentObserver
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import androidx.lifecycle.LifecycleService
import androidx.lifecycle.lifecycleScope
import com.khui13.snaptag.data.local.datastore.AppPreferencesDataStore
import com.khui13.snaptag.domain.usecase.tag.GetFavoriteTagsUseCase
import com.khui13.snaptag.notification.SnapTagNotificationManager
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

private const val NOTIFICATION_ID_FOREGROUND = 1001
private const val DEBOUNCE_MS = 3000L

@AndroidEntryPoint
class ScreenshotDetectionService : LifecycleService() {

    @Inject lateinit var notificationManager: SnapTagNotificationManager
    @Inject lateinit var getFavoriteTagsUseCase: GetFavoriteTagsUseCase
    @Inject lateinit var preferences: AppPreferencesDataStore

    private var lastDetectedUri: String? = null
    private var lastDetectedTime: Long = 0

    private val contentObserver = object : ContentObserver(Handler(Looper.getMainLooper())) {
        override fun onChange(selfChange: Boolean, uri: Uri?) {
            super.onChange(selfChange, uri)
            onMediaStoreChanged()
        }
    }

    override fun onCreate() {
        super.onCreate()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val notification = notificationManager.buildForegroundServiceNotification()
        startForeground(NOTIFICATION_ID_FOREGROUND, notification)
        registerContentObserver()
        return START_STICKY
    }

    override fun onDestroy() {
        unregisterContentObserver()
        com.khui13.snaptag.worker.ServiceRestartWorker.enqueue(applicationContext)
        super.onDestroy()
    }

    private fun registerContentObserver() {
        contentResolver.registerContentObserver(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            true,
            contentObserver
        )
    }

    private fun unregisterContentObserver() {
        contentResolver.unregisterContentObserver(contentObserver)
    }

    private fun onMediaStoreChanged() {
        lifecycleScope.launch {
            val enabled = preferences.isAutoDetectEnabled.first()
            if (!enabled) return@launch
            withContext(Dispatchers.IO) {
                val latestUri = queryLatestScreenshotUri() ?: return@withContext
                if (latestUri == lastDetectedUri && (System.currentTimeMillis() - lastDetectedTime) < DEBOUNCE_MS) return@withContext
                lastDetectedUri = latestUri
                lastDetectedTime = System.currentTimeMillis()
                val favoriteTags = getFavoriteTagsUseCase().first()
                val dismissSeconds = preferences.notificationDismissSeconds.first()
                withContext(Dispatchers.Main) {
                    notificationManager.showTaggingNotification(latestUri, favoriteTags, dismissSeconds)
                }
            }
        }
    }

    private fun queryLatestScreenshotUri(): String? {
        val projection = arrayOf(MediaStore.Images.Media._ID)
        val sortOrder = "${MediaStore.Images.Media.DATE_ADDED} DESC"
        contentResolver.query(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            projection,
            null,
            null,
            sortOrder
        )?.use { cursor ->
            if (cursor.moveToFirst()) {
                val id = cursor.getLong(cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID))
                return Uri.withAppendedPath(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, id.toString()).toString()
            }
        }
        return null
    }
}
