package com.khui13.snaptag.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.khui13.snaptag.presentation.main.MainScreen
import com.khui13.snaptag.presentation.settings.SettingsScreen
import com.khui13.snaptag.presentation.tagging.TaggingScreen

@Composable
fun SnapTagNavHost(
    navController: NavHostController,
    initialScreenshotUri: String? = null
) {
    if (initialScreenshotUri != null) {
        androidx.compose.runtime.LaunchedEffect(initialScreenshotUri) {
            navController.navigate(SnapTagNavRoute.Tagging.createRoute(initialScreenshotUri))
        }
    }
    NavHost(
        navController = navController,
        startDestination = SnapTagNavRoute.Main.route
    ) {
        composable(SnapTagNavRoute.Main.route) {
            MainScreen(navController = navController)
        }
        composable(
            SnapTagNavRoute.Folder.ROUTE,
            arguments = listOf(navArgument(SnapTagNavRoute.Folder.ARG_TAG_NAME) { type = NavType.StringType })
        ) { backStackEntry ->
            val tagName = backStackEntry.arguments?.getString(SnapTagNavRoute.Folder.ARG_TAG_NAME) ?: ""
            // FolderDetailScreen은 Phase에서 별도 구현 예정. 일단 메인으로 돌아가기
            navController.popBackStack()
        }
        composable(
            SnapTagNavRoute.Tagging.ROUTE,
            arguments = listOf(navArgument(SnapTagNavRoute.Tagging.ARG_URI) {
                type = NavType.StringType
                nullable = true
                defaultValue = null
            })
        ) { backStackEntry ->
            val uri = backStackEntry.arguments?.getString(SnapTagNavRoute.Tagging.ARG_URI)
            TaggingScreen(
                navController = navController,
                screenshotUri = uri
            )
        }
        composable(SnapTagNavRoute.Settings.route) {
            SettingsScreen(navController = navController)
        }
    }
}
