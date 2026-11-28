package com.videostar.app.navigation

sealed class Screen(val route: String) {
    data object Splash : Screen("splash")
    data object Home : Screen("home")
    data object Explore : Screen("explore")
    data object Search : Screen("search")
    data object VideoPlayer : Screen("player/{videoId}") {
        fun createRoute(videoId: String): String = "player/$videoId"
    }
    data object WatchHistory : Screen("history")
    data object Profile : Screen("profile")
    data object AdminLogin : Screen("admin_login")
    data object AdminDashboard : Screen("admin_dashboard")
    data object UploadVideo : Screen("upload_video?videoId={videoId}") {
        fun createRoute(videoId: String? = null): String =
            if (videoId.isNullOrBlank()) "upload_video" else "upload_video?videoId=$videoId"
    }
}
