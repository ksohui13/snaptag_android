package com.khui13.snaptag

import android.app.Application
import android.content.Intent
import androidx.core.content.ContextCompat
import com.khui13.snaptag.notification.SnapTagNotificationManager
import com.khui13.snaptag.service.ScreenshotDetectionService
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class SnapTagApplication : Application() {

    @Inject lateinit var notificationManager: SnapTagNotificationManager

    override fun onCreate() {
        super.onCreate()
        notificationManager.createChannels()
        startScreenshotDetectionService()
    }

    private fun startScreenshotDetectionService() {
        val intent = Intent(this, ScreenshotDetectionService::class.java)
        ContextCompat.startForegroundService(this, intent)
    }
}
