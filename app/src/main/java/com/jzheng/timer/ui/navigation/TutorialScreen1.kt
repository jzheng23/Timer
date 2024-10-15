package com.jzheng.timer.ui.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.navigation.NavHostController
import com.jzheng.timer.tools.MyPermissionManager
import com.jzheng.timer.ui.defaultPadding
import com.jzheng.timer.ui.theme.TimerTheme
import com.jzheng.timer.ui.usePollState

@Composable
fun TutorialScreen1(
    navController: NavHostController,
    viewModel: SharedViewModel
) {
    val context = LocalContext.current
    val isNotificationEnabled by usePollState {
        MyPermissionManager.checkNotificationPermission(context)
    }

    TimerTheme {
        Scaffold { paddingValues ->
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(
                        text = "Tutorial 1",
                        style = MaterialTheme.typography.headlineMedium,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(defaultPadding))
                    Button(
                        onClick = {
                            viewModel.isTutorial1Completed = true
                            navController.navigate("home")
                        }) {
                        Text(text = "Complete")
                    }
                }

            }
        }

    }
}
