package com.videostar.app.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.videostar.app.core.theme.VideoStarBlack
import com.videostar.app.data.model.UserRole
import com.videostar.app.data.repository.AuthRepository
import com.videostar.app.data.repository.VideoRepository
import com.videostar.app.ui.components.VideoStarBottomBar
import com.videostar.app.ui.screens.AdminDashboardScreen
import com.videostar.app.ui.screens.AdminLoginScreen
import com.videostar.app.ui.screens.ExploreScreen
import com.videostar.app.ui.screens.HomeScreen
import com.videostar.app.ui.screens.ProfileScreen
import com.videostar.app.ui.screens.SearchScreen
import com.videostar.app.ui.screens.SplashScreen
import com.videostar.app.ui.screens.UploadVideoScreen
import com.videostar.app.ui.screens.VideoPlayerScreen
import com.videostar.app.ui.screens.WatchHistoryScreen
import com.videostar.app.ui.viewmodel.AdminViewModel
import com.videostar.app.ui.viewmodel.ExploreViewModel
import com.videostar.app.ui.viewmodel.HistoryViewModel
import com.videostar.app.ui.viewmodel.HomeViewModel
import com.videostar.app.ui.viewmodel.ProfileViewModel
import com.videostar.app.ui.viewmodel.SearchViewModel
import com.videostar.app.ui.viewmodel.VideoPlayerViewModel
import com.videostar.app.ui.viewmodel.VideoStarViewModelFactory

@Composable
fun VideoStarNavGraph(
    authRepository: AuthRepository,
    videoRepository: VideoRepository,
    firebaseConfigured: Boolean,
    onToggleFullscreen: (Boolean) -> Unit
) {
    val navController = rememberNavController()
    val factory = VideoStarViewModelFactory(authRepository, videoRepository)

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val bottomBarRoutes = setOf(
        Screen.Home.route,
        Screen.Explore.route,
        Screen.WatchHistory.route,
        Screen.Profile.route
    )

    val currentUser by authRepository.observeCurrentUser()
        .collectAsStateWithLifecycle(initialValue = com.videostar.app.data.model.UserProfile())

    Scaffold(
        containerColor = VideoStarBlack,
        bottomBar = {
            if (currentRoute in bottomBarRoutes) {
                VideoStarBottomBar(
                    currentRoute = currentRoute,
                    onNavigate = { targetRoute ->
                        navController.navigate(targetRoute) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Splash.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            // 1. Splash Screen
            composable(Screen.Splash.route) {
                SplashScreen(
                    onFinished = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Splash.route) { inclusive = true }
                        }
                    }
                )
            }

            // 2. Home Screen
            composable(Screen.Home.route) {
                val vm: HomeViewModel = viewModel(factory = factory)
                HomeScreen(
                    viewModel = vm,
                    firebaseConfigured = firebaseConfigured,
                    onSearchClick = { navController.navigate(Screen.Search.route) },
                    onVideoClick = { videoId -> navController.navigate(Screen.VideoPlayer.createRoute(videoId)) },
                    onProfileClick = { navController.navigate(Screen.Profile.route) }
                )
            }

            // 3. Explore Screen
            composable(Screen.Explore.route) {
                val vm: ExploreViewModel = viewModel(factory = factory)
                ExploreScreen(
                    viewModel = vm,
                    firebaseConfigured = firebaseConfigured,
                    onSearchClick = { navController.navigate(Screen.Search.route) },
                    onVideoClick = { videoId -> navController.navigate(Screen.VideoPlayer.createRoute(videoId)) }
                )
            }

            // 4. Search Screen
            composable(Screen.Search.route) {
                val vm: SearchViewModel = viewModel(factory = factory)
                SearchScreen(
                    viewModel = vm,
                    onBack = { navController.popBackStack() },
                    onVideoClick = { videoId -> navController.navigate(Screen.VideoPlayer.createRoute(videoId)) }
                )
            }

            // 5. Video Player Screen (Media3 ExoPlayer 720p/1080p MP4 + Fullscreen + Likes/Comments/Share)
            composable(
                route = Screen.VideoPlayer.route,
                arguments = listOf(navArgument("videoId") { type = NavType.StringType })
            ) { entry ->
                val videoId = entry.arguments?.getString("videoId").orEmpty()
                val vm: VideoPlayerViewModel = viewModel(factory = factory)
                VideoPlayerScreen(
                    videoId = videoId,
                    viewModel = vm,
                    currentUser = currentUser,
                    onBack = {
                        onToggleFullscreen(false)
                        navController.popBackStack()
                    },
                    onToggleFullscreen = onToggleFullscreen,
                    onOpenVideo = { nextId ->
                        navController.navigate(Screen.VideoPlayer.createRoute(nextId))
                    }
                )
            }

            // 6. Watch History Screen
            composable(Screen.WatchHistory.route) {
                val vm: HistoryViewModel = viewModel(factory = factory)
                WatchHistoryScreen(
                    viewModel = vm,
                    currentUser = currentUser,
                    onVideoClick = { videoId -> navController.navigate(Screen.VideoPlayer.createRoute(videoId)) },
                    onSignInClick = { navController.navigate(Screen.Profile.route) }
                )
            }

            // 7. User Profile Screen
            composable(Screen.Profile.route) {
                val vm: ProfileViewModel = viewModel(factory = factory)
                ProfileScreen(
                    viewModel = vm,
                    firebaseConfigured = firebaseConfigured,
                    onOpenHistory = { navController.navigate(Screen.WatchHistory.route) },
                    onOpenAdminPortal = {
                        if (currentUser.role == UserRole.OWNER_ADMIN) {
                            navController.navigate(Screen.AdminDashboard.route)
                        } else {
                            navController.navigate(Screen.AdminLogin.route)
                        }
                    }
                )
            }

            // 8. Admin Login Screen
            composable(Screen.AdminLogin.route) {
                val vm: AdminViewModel = viewModel(factory = factory)
                AdminLoginScreen(
                    viewModel = vm,
                    firebaseConfigured = firebaseConfigured,
                    onBack = { navController.popBackStack() },
                    onAdminAuthenticated = {
                        navController.navigate(Screen.AdminDashboard.route) {
                            popUpTo(Screen.AdminLogin.route) { inclusive = true }
                        }
                    }
                )
            }

            // 9. Admin Dashboard Screen (Owner-Only, backed by Firestore & Storage Rules)
            composable(Screen.AdminDashboard.route) {
                val vm: AdminViewModel = viewModel(factory = factory)
                AdminDashboardScreen(
                    viewModel = vm,
                    onBack = { navController.popBackStack() },
                    onUploadNewClick = { navController.navigate(Screen.UploadVideo.createRoute()) },
                    onEditVideoClick = { videoId -> navController.navigate(Screen.UploadVideo.createRoute(videoId)) },
                    onPreviewVideoClick = { videoId -> navController.navigate(Screen.VideoPlayer.createRoute(videoId)) },
                    onSignedOut = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Home.route) { inclusive = false }
                        }
                    }
                )
            }

            // 10. Upload / Edit Video Screen (Owner-Only MP4 720p/1080p + Thumbnail Upload)
            composable(
                route = Screen.UploadVideo.route,
                arguments = listOf(
                    navArgument("videoId") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                )
            ) { entry ->
                val editVideoId = entry.arguments?.getString("videoId")
                val vm: AdminViewModel = viewModel(factory = factory)
                UploadVideoScreen(
                    editVideoId = editVideoId,
                    viewModel = vm,
                    onBack = { navController.popBackStack() },
                    onUploadComplete = { navController.popBackStack() }
                )
            }
        }
    }
}
