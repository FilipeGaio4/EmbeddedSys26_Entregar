package com.rftoolkit.ui.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.rftoolkit.ui.capture_auto.CaptureAutoScreen
import com.rftoolkit.ui.capture_manual.CaptureManualScreen
import com.rftoolkit.ui.jam.JamScreen
import com.rftoolkit.ui.menu.MenuScreen
import com.rftoolkit.ui.recordings.RecordingsScreen
import com.rftoolkit.ui.replay.ReplayScreen
import com.rftoolkit.ui.settings.SettingsScreen
import com.rftoolkit.ui.splash.SplashScreen

object RfRoutes {
    const val SPLASH = "splash"
    const val MENU = "menu"
    const val CAPTURE_AUTO = "capture_auto"
    const val CAPTURE_MANUAL = "capture_manual"
    const val JAM = "jam"
    const val RECORDINGS = "recordings"
    const val REPLAY = "replay/{filename}?id={id}"
    const val SETTINGS = "settings"

    fun replayRoute(filename: String, id: String): String =
        "replay/$filename?id=$id"
}

@Composable
fun RfNavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = RfRoutes.SPLASH,
        enterTransition = { EnterTransition.None },
        exitTransition = { ExitTransition.None },
        popEnterTransition = { EnterTransition.None },
        popExitTransition = { ExitTransition.None }
    ) {
        composable(RfRoutes.SPLASH) {
            SplashScreen(
                onNavigateToMenu = {
                    navController.navigate(RfRoutes.MENU) {
                        popUpTo(RfRoutes.SPLASH) { inclusive = true }
                    }
                }
            )
        }

        composable(RfRoutes.MENU) {
            MenuScreen(
                onNavigateToCaptureAuto = { navController.navigate(RfRoutes.CAPTURE_AUTO) },
                onNavigateToCaptureManual = { navController.navigate(RfRoutes.CAPTURE_MANUAL) },
                onNavigateToJam = { navController.navigate(RfRoutes.JAM) },
                onNavigateToRecordings = { navController.navigate(RfRoutes.RECORDINGS) },
                onNavigateToSettings = { navController.navigate(RfRoutes.SETTINGS) }
            )
        }

        composable(RfRoutes.CAPTURE_AUTO) {
            CaptureAutoScreen(
                onBack = { navController.popBackStack() },
                onNavigateToReplay = { filename, id ->
                    navController.navigate(RfRoutes.replayRoute(filename, id))
                }
            )
        }

        composable(RfRoutes.CAPTURE_MANUAL) {
            CaptureManualScreen(
                onBack = { navController.popBackStack() }
            )
        }

        composable(RfRoutes.JAM) {
            JamScreen(
                onBack = { navController.popBackStack() }
            )
        }

        composable(RfRoutes.RECORDINGS) {
            RecordingsScreen(
                onBack = { navController.popBackStack() },
                onNavigateToReplay = { filename, id ->
                    navController.navigate(RfRoutes.replayRoute(filename, id))
                }
            )
        }

        composable(
            route = RfRoutes.REPLAY,
            arguments = listOf(
                navArgument("filename") { type = NavType.StringType },
                navArgument("id") { type = NavType.StringType; defaultValue = "" }
            )
        ) {
            ReplayScreen(
                onBack = { navController.popBackStack() }
            )
        }

        composable(RfRoutes.SETTINGS) {
            SettingsScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}
