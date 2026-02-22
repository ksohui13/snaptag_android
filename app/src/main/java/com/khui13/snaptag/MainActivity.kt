package com.khui13.snaptag

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.rememberNavController
import dagger.hilt.android.AndroidEntryPoint
import com.khui13.snaptag.presentation.navigation.SnapTagNavHost
import com.khui13.snaptag.ui.theme.SnaptagTheme

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SnaptagTheme {
                val navController = rememberNavController()
                SnapTagNavHost(navController = navController)
            }
        }
    }
}