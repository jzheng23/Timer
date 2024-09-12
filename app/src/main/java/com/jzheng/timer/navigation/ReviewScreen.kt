package com.jzheng.timer.navigation

import android.app.Application
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.jzheng.timer.R
import com.jzheng.timer.ui.InputCard
import com.jzheng.timer.ui.RadioButtonGroup
import com.jzheng.timer.ui.ReviewCard
import com.jzheng.timer.ui.SwitchCard
import com.jzheng.timer.ui.theme.TimerTheme

@Composable
fun ReviewScreen(navController: NavController) {

    val sharedViewModel = viewModel<SharedViewModel>(
        factory = TutorialScreenViewModelFactory(LocalContext.current.applicationContext as Application)
    )
    val options = sharedViewModel.options

    TimerTheme {
        Surface(
            modifier = Modifier
                .fillMaxSize(),
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Settings review",
                        style = MaterialTheme.typography.headlineSmall,
                        modifier = Modifier.padding(bottom = 16.dp),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = stringResource(R.string.review) ,
                        style = MaterialTheme.typography.bodyLarge
                    )
                    ReviewCard(
                        title = "Threshold",
                        onAuthClick = { navController.navigate("tutorialPage/1") }
                    ) {
                        InputCard(
                            desc = "Set your threshold",
                            value = sharedViewModel.thresholdInMinute,
                            label = "The threshold",
                            onValueChange = {
                                sharedViewModel.thresholdInMinute = it
                                sharedViewModel.saveThresholdInMinute()
                            },
                        )
                    }
                    ReviewCard(
                        title = "Color change",
                        onAuthClick = {navController.navigate("tutorialPage/2")}
                    ) {
                        SwitchCard(
                            desc = "Enable/disable the color change",
                            isChecked = sharedViewModel.isColorEnabled,
                            onCheckedChange = {
                                if (it) {
                                    sharedViewModel.saveColorTheme(1)
                                } else {
                                    sharedViewModel.saveColorTheme(0)
                                }
                                sharedViewModel.isColorEnabled = it
                            }
                        )
                        SwitchCard(
                            desc = "Use yellow instead of red (for color-blind)",
                            isChecked = sharedViewModel.isYellowEnabled,
                            onCheckedChange = {
                                if (it) {
                                    sharedViewModel.saveColorTheme(2)
                                } else {
                                    sharedViewModel.saveColorTheme(1)
                                }
                                sharedViewModel.isYellowEnabled = it
                            },
                            isEnabled = sharedViewModel.isColorEnabled
                        )
                    }
                    ReviewCard(
                        title = "Toast message",
                        onAuthClick = {navController.navigate("tutorialPage/3")}
                    ) {
                        RadioButtonGroup(
                            desc = "When to show the toast message?",
                            options = options,
                            selectedOption = sharedViewModel.messageFrequency,
                            onOptionSelected = {
                                sharedViewModel.saveMessageFrequency(it)
                            }
                        )
                    }
                    ReviewCard(
                        title = "Animation",
                        onAuthClick = {navController.navigate("tutorialPage/4")}
                    ) {
                        RadioButtonGroup(
                            desc = "When to show the animation?",
                            options = options,
                            selectedOption = sharedViewModel.animationFrequency,
                            onOptionSelected = {
                                sharedViewModel.saveAnimationFrequency(it)
                            }
                        )
                        RadioButtonGroup(
                            desc = "Which animation to show?",
                            options = listOf("Blinking", "Circling"),
                            selectedOption = sharedViewModel.selectedAnimation,
                            isEnabled = (sharedViewModel.animationFrequency != "Never/disabled"),
                            onOptionSelected = {
                                sharedViewModel.saveSelectedAnimation(it)
                            }
                        )
                    }
                    ReviewCard(
                        title = "Sound",
                        onAuthClick = {navController.navigate("tutorialPage/5")}
                    ) {
                        RadioButtonGroup(
                            desc = "When to play the sound?",
                            options = options,
                            selectedOption = if (sharedViewModel.checkRingerMode() == 2) {
                                sharedViewModel.soundFrequency
                            } else options[2],
                            isEnabled = (sharedViewModel.checkRingerMode() == 2),
                            onOptionSelected = {
                                sharedViewModel.saveSoundFrequency(it)
                            }
                        )
                    }
                    ReviewCard(
                        title = "Vibration",
                        onAuthClick = {navController.navigate("tutorialPage/6")}
                    ) {
                        RadioButtonGroup(
                            desc = "When to play the vibration?",
                            options = options,
                            selectedOption = if (sharedViewModel.checkRingerMode() != 0) {
                                sharedViewModel.vibrationFrequency
                            } else options[2],
                            isEnabled = (sharedViewModel.checkRingerMode() != 0),
                            onOptionSelected = {
                                sharedViewModel.saveVibrationFrequency(it)
                            }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Button(
                        onClick = { navController.navigate("home")}
                    ) {
                        Text("Confirm" )
                    }
                }
            }
        }
    }
}