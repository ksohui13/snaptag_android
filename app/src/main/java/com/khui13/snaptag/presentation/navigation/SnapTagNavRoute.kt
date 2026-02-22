package com.khui13.snaptag.presentation.navigation

/**
 * 타입 안전 네비게이션 Route 정의.
 */
sealed class SnapTagNavRoute(val route: String) {
    data object Main : SnapTagNavRoute("main")
    data object Search : SnapTagNavRoute("search")
    data object Settings : SnapTagNavRoute("settings")

    data class Folder(val tagName: String) : SnapTagNavRoute("folder/$tagName") {
        companion object {
            const val ARG_TAG_NAME = "tagName"
            const val ROUTE = "folder/{$ARG_TAG_NAME}"
            fun createRoute(tagName: String) = "folder/$tagName"
        }
    }

    data class Tagging(val uri: String? = null) : SnapTagNavRoute(
        if (uri != null) "tagging?uri=$uri" else "tagging"
    ) {
        companion object {
            const val ARG_URI = "uri"
            const val ROUTE = "tagging?$ARG_URI={$ARG_URI}"
            fun createRoute(uri: String?) = if (uri != null) "tagging?$ARG_URI=$uri" else "tagging"
        }
    }
}
