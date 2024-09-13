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
        composable("review") { ReviewScreen(navController) }

        // Tutorial pages
        composable("intro") {
            IntroPage(
                viewModel = sharedViewModel,
                onPreviousClick = { navController.navigateUp() },
                onNextClick = { navController.navigate("threshold") }
            )
        }
        composable("threshold") {
            ThresholdPage(
                viewModel = sharedViewModel,
                onPreviousClick = { navController.navigate("intro") },
                onNextClick = { navController.navigate("color_change") }
            )
        }
        composable("color_change") {
            ColorChangePage(
                viewModel = sharedViewModel,
                onPreviousClick = { navController.navigate("threshold") },
                onNextClick = { navController.navigate("message") }
            )
        }
        composable("message") {
            MessagePage(
                viewModel = sharedViewModel,
                onPreviousClick = { navController.navigate("color_change") },
                onNextClick = { navController.navigate("animation") }
            )
        }
        composable("animation") {
            AnimationPage(
                viewModel = sharedViewModel,
                onPreviousClick = { navController.navigate("message") },
                onNextClick = { navController.navigate("sound") }
            )
        }
        composable("sound") {
            SoundPage(
                viewModel = sharedViewModel,
                onPreviousClick = { navController.navigate("animation") },
                onNextClick = { navController.navigate("vibration") }
            )
        }
        composable("vibration") {
            VibrationPage(
                viewModel = sharedViewModel,
                onPreviousClick = { navController.navigate("sound") },
                onNextClick = { navController.navigate("review") }
            )
        }
    }
}