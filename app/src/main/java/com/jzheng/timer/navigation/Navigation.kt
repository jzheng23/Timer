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
    val sharedViewModel = viewModel<SharedViewModel>(
        factory = TutorialScreenViewModelFactory(LocalContext.current.applicationContext as Application)
    )
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "home") {
        composable("home") { HomeScreen(navController) }
        composable("tutorial") { TutorialScreen(navController) }
        composable("debug") { DebugScreen(navController) }
        composable("review") { ReviewScreen(navController) }
        composable("tutorialPage/{pageId}") { backStackEntry ->
            val pageId = backStackEntry.arguments?.getString("pageId") ?: "0"
            val page = sharedViewModel.tutorialPages[pageId.toInt()] // Assuming pageId is an index
            TutorialPageView(page = page, navController = navController)
        }
    }
}