package com.jzheng.timer.navigation

import android.app.Application
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

@Composable
fun Navigation() {
    val context = LocalContext.current
    val sharedViewModel: SharedViewModel = viewModel(
        factory = SharedViewModelFactory(context.applicationContext as Application)
    )
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "home") {
        composable("home") { HomeScreen(navController) }
        composable("debug") { DebugScreen(navController) }
        composable("content") {
            ContentScreen(
                viewModel = sharedViewModel,
                navController
            )
        }
        composable("review") {
            ReviewScreen(
                sharedViewModel = sharedViewModel,
                navController
            )
        }

        // Tutorial pages
        composable("intro") {
            IntroPage(
                navController
            )
        }
        composable("threshold") {
            ThresholdPage(
                viewModel = sharedViewModel,
                navController
            )
        }
        composable("threshold_2") {
            ThresholdPage2(
                viewModel = sharedViewModel,
                navController
            )
        }
        composable("threshold_3") {
            ThresholdPage3(
                viewModel = sharedViewModel,
                navController
            )
        }
        composable("threshold_4") {
            ThresholdPage4(
                viewModel = sharedViewModel,
                navController
            )
        }
        composable("color_change") {
            ColorChangePage(
                viewModel = sharedViewModel,
                navController
            )
        }
        composable("message") {
            MessagePage(
                viewModel = sharedViewModel,
                navController
            )
        }
        composable("animation") {
            AnimationPage(
                viewModel = sharedViewModel,
                navController
            )
        }
        composable("sound") {
            SoundPage(
                viewModel = sharedViewModel,
                navController
            )
        }
        composable("vibration") {
            VibrationPage(
                viewModel = sharedViewModel,
                navController
            )
        }
    }
}