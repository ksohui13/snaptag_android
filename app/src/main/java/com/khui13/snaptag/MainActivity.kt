package com.khui13.snaptag

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.rememberNavController
import com.khui13.snaptag.notification.EXTRA_SCREENSHOT_URI
import com.khui13.snaptag.presentation.navigation.SnapTagNavHost
import com.khui13.snaptag.ui.theme.SnaptagTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val initialScreenshotUri = intent?.getStringExtra(EXTRA_SCREENSHOT_URI)
        setContent {
            SnaptagTheme {
                val navController = rememberNavController()
                SnapTagNavHost(
                    navController = navController,
                    initialScreenshotUri = initialScreenshotUri
                )
            }
        }
    }
}