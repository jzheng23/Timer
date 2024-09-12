package com.jzheng.timer.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import com.google.accompanist.systemuicontroller.rememberSystemUiController
import com.jzheng.timer.isSystemInDarkTheme
import com.jzheng.timer.ui.ButtonCard
import com.jzheng.timer.ui.defaultPadding
import com.jzheng.timer.ui.theme.TimerTheme


@Composable
fun HomeScreen(
    navController: NavHostController,
) {
    TimerTheme {
        val systemUiController = rememberSystemUiController()
        val context = LocalContext.current
        val useDarkIcons = !isSystemInDarkTheme(context)
        SideEffect {
            systemUiController.setSystemBarsColor(
                color = if (useDarkIcons) Color.White else Color.Black,
                darkIcons = useDarkIcons
            )
        }
        Scaffold { paddingValues ->
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
            ) {
                Column(
                    verticalArrangement = Arrangement.Top,
                    horizontalAlignment = Alignment.Start,
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .fillMaxSize()
                        .padding(defaultPadding * 2)
                ) {
                    ButtonCard(
                        desc = "Open the tutorial page",
                        onAuthClick = { navController.navigate("tutorial") },
                        buttonText = "Open"
                    )

                    ButtonCard(
                        desc = "Open the debug page",
                        onAuthClick = { navController.navigate("debug") },
                        buttonText = "Open"
                    )

                    ButtonCard(
                        desc = "Open the review page",
                        onAuthClick = { navController.navigate("review") },
                        buttonText = "Open"
                    )
                }
            }
        }
    }

}