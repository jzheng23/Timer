package com.jzheng.timer.navigation

import android.app.Application
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.jzheng.timer.R
import com.jzheng.timer.data.TutorialPage
import com.jzheng.timer.ui.ButtonCard
import com.jzheng.timer.ui.InputCard
import com.jzheng.timer.ui.RadioButtonGroup
import com.jzheng.timer.ui.ReviewCard
import com.jzheng.timer.ui.SwitchCard
import com.jzheng.timer.ui.theme.TimerTheme

@Composable
fun TutorialPageTemplate(
    page: TutorialPage,
    onPreviousClick: () -> Unit,
    onNextClick: () -> Unit,
    isFirstPage: Boolean,
    isLastPage: Boolean
) {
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
                        text = page.title,
                        style = MaterialTheme.typography.headlineSmall,
                        modifier = Modifier.padding(bottom = 16.dp),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = page.description,
                        style = MaterialTheme.typography.bodyLarge
                    )
                    page.content()
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Button(
                        onClick = onPreviousClick,
                        enabled = !isFirstPage
                    ) {
                        Text("Previous")
                    }

                    Button(
                        onClick = onNextClick,
                        enabled = page.isNextEnabled
                    ) {
                        Text(if (isLastPage) "Confirm" else "Next")
                    }
                }
            }
        }
    }
}

@Composable
fun TutorialScreen(navController: NavController) {

    val tutorialScreenViewModel = viewModel<TutorialScreenViewModel>(
        factory = TutorialScreenViewModelFactory(LocalContext.current.applicationContext as Application)
    )
    val options = tutorialScreenViewModel.options

    @Composable
    fun ToReviewPage(){
        if (tutorialScreenViewModel.isVibrationTested) {
            Column{
                Spacer(modifier = Modifier.weight(1f))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Button(
                        onClick = { tutorialScreenViewModel.setPageIndex(7) },
                    ) {
                        Text("Back to review")
                    }
                }
            }

        }
    }
    val tutorialPages = listOf(
        TutorialPage(
            title = "More noticeable features",
            description = stringResource(R.string.intro_features),
            isNextEnabled = true
        ) {},
        TutorialPage(
            title = "Threshold of session length",
            description = stringResource(R.string.threshold),
            isNextEnabled = true
        ) {
            TableContent()
            Text(
                text = stringResource(R.string.table_desc),
                style = MaterialTheme.typography.bodyLarge,
            )
            Spacer(modifier = Modifier.height(10.dp))
            InputCard(
                desc = "Set your threshold",
                value = tutorialScreenViewModel.thresholdInMinute,
                label = "The threshold",
                onValueChange = {
                    tutorialScreenViewModel.thresholdInMinute = it
                    tutorialScreenViewModel.saveThresholdInMinute()
                },
            )
            Spacer(modifier = Modifier.height(10.dp))
        },
        TutorialPage(
            title = "Color change",
            description = stringResource(R.string.color_change),
            isNextEnabled = tutorialScreenViewModel.isColorTested
        ) {
            ButtonCard(
                desc = "Change the icon color",
                onAuthClick = {
                    tutorialScreenViewModel.testColor()
                    tutorialScreenViewModel.isColorTested = true
                },
                buttonText = "Test"
            )
            SwitchCard(
                desc = "Enable/disable the color change",
                isChecked = tutorialScreenViewModel.isColorEnabled,
                onCheckedChange = {
                    if (it) {
                        tutorialScreenViewModel.saveColorTheme(1)
                    } else {
                        tutorialScreenViewModel.saveColorTheme(0)
                    }
                    tutorialScreenViewModel.isColorEnabled = it
                }
            )
            SwitchCard(
                desc = "Use yellow instead of red (for color-blind)",
                isChecked = tutorialScreenViewModel.isYellowEnabled,
                onCheckedChange = {
                    if (it) {
                        tutorialScreenViewModel.saveColorTheme(2)
                    } else {
                        tutorialScreenViewModel.saveColorTheme(1)
                    }
                    tutorialScreenViewModel.isYellowEnabled = it
                },
                isEnabled = tutorialScreenViewModel.isColorEnabled
            )
        },
        TutorialPage(
            title = "Toast message",
            description = stringResource(R.string.toast_message_test),
            isNextEnabled = tutorialScreenViewModel.isMessageTested
        ) {
            ButtonCard(
                desc = "Show a toast message",
                onAuthClick = {
                    tutorialScreenViewModel.testMessage()
                    tutorialScreenViewModel.isMessageTested = true
                },
                buttonText = "Test"
            )
            RadioButtonGroup(
                desc = "When to show the toast message?",
                options = options,
                selectedOption = tutorialScreenViewModel.messageFrequency,
                onOptionSelected = {
                    tutorialScreenViewModel.saveMessageFrequency(it)
                }
            )
        },
        TutorialPage(
            title = "Animation",
            description = stringResource(id = R.string.animation),
            isNextEnabled = tutorialScreenViewModel.isAnimationTested
        ) {
            ButtonCard(
                desc = "Play an animation",
                onAuthClick = {
                    tutorialScreenViewModel.testAnimation()
                    tutorialScreenViewModel.isAnimationTested = true
                },
                buttonText = "Test"
            )
            RadioButtonGroup(
                desc = "When to show the animation?",
                options = options,
                selectedOption = tutorialScreenViewModel.animationFrequency,
                onOptionSelected = {
                    tutorialScreenViewModel.saveAnimationFrequency(it)
                }
            )
            RadioButtonGroup(
                desc = "Which animation to show?",
                options = listOf("Blinking", "Circling"),
                selectedOption = tutorialScreenViewModel.selectedAnimation,
                isEnabled = (tutorialScreenViewModel.animationFrequency != "Never/disabled"),
                onOptionSelected = {
                    tutorialScreenViewModel.saveSelectedAnimation(it)
                }
            )
        },
        TutorialPage(
            title = "Sound",
            description = stringResource(R.string.play_sound),
            isNextEnabled = tutorialScreenViewModel.isSoundTested
        ) {
            var showDialog by remember { mutableStateOf(false) }
            ButtonCard(
                desc = "Play a sound",
                onAuthClick = {
                    if (tutorialScreenViewModel.checkRingerMode() == 2) {
                        tutorialScreenViewModel.testSound()
                        tutorialScreenViewModel.isSoundTested = true
                    } else {
                        showDialog = true
                    }
                },
                buttonText = "Test"
            )
            if (showDialog) {
                AlertDialog(
                    onDismissRequest = { showDialog = false },
                    title = {
                        Text("Phone is muted")
                    },
                    text = {
                        Text(stringResource(R.string.sound_permission))
                    },
                    confirmButton = {
                        Button(
                            onClick = { showDialog = false }
                        ) {
                            Text("Confirm")
                        }
                    },
                    dismissButton = {
                        Button(
                            onClick = {
                                tutorialScreenViewModel.isSoundTested = true
                                tutorialScreenViewModel.saveSoundFrequency(options[2])

                                showDialog = false
                            }
                        ) {
                            Text("Skip")
                        }
                    }
                )
            }
            RadioButtonGroup(
                desc = "When to play the sound?",
                options = options,
                selectedOption = if (tutorialScreenViewModel.checkRingerMode() == 2) {
                    tutorialScreenViewModel.soundFrequency
                } else options[2],
                isEnabled = (tutorialScreenViewModel.checkRingerMode() == 2),
                onOptionSelected = {
                    tutorialScreenViewModel.saveSoundFrequency(it)
                }
            )
        },
        TutorialPage(
            title = "Vibration",
            description = stringResource(R.string.play_vib),
            isNextEnabled = tutorialScreenViewModel.isVibrationTested
        ) {
            var showDialog by remember { mutableStateOf(false) }
            ButtonCard(
                desc = "Play a vibration",
                onAuthClick = {
                    if (tutorialScreenViewModel.checkRingerMode() != 0) {
                        tutorialScreenViewModel.testVibration()
                        tutorialScreenViewModel.isVibrationTested = true
                    } else {
                        showDialog = true
                    }
                },
                buttonText = "Test"
            )
            if (showDialog) {
                AlertDialog(
                    onDismissRequest = { showDialog = false },
                    title = {
                        Text("Vibration is disabled")
                    },
                    text = {
                        Text(stringResource(R.string.vibration_permission))
                    },
                    confirmButton = {
                        Button(
                            onClick = { showDialog = false }
                        ) {
                            Text("Confirm")
                        }
                    },
                    dismissButton = {
                        Button(
                            onClick = {
                                tutorialScreenViewModel.isVibrationTested = true
                                tutorialScreenViewModel.saveVibrationFrequency(options[2])
                                showDialog = false
                            }
                        ) {
                            Text("Skip")
                        }
                    }
                )
            }
            RadioButtonGroup(
                desc = "When to play the vibration?",
                options = options,
                selectedOption = if (tutorialScreenViewModel.checkRingerMode() != 0) {
                    tutorialScreenViewModel.vibrationFrequency
                } else options[2],
                isEnabled = (tutorialScreenViewModel.checkRingerMode() != 0),
                onOptionSelected = {
                    tutorialScreenViewModel.saveVibrationFrequency(it)
                }
            )
//            ToReviewPage()
        },
        TutorialPage(
            title = "Review",
            description = stringResource(R.string.review),
            isNextEnabled = true
        ) {
            ReviewCard(
                title = "Threshold",
                onAuthClick = { tutorialScreenViewModel.setPageIndex(1) }
            ) {
                InputCard(
                    desc = "Set your threshold",
                    value = tutorialScreenViewModel.thresholdInMinute,
                    label = "The threshold",
                    onValueChange = {
                        tutorialScreenViewModel.thresholdInMinute = it
                        tutorialScreenViewModel.saveThresholdInMinute()
                    },
                )
            }
            ReviewCard(
                title = "Color change",
                onAuthClick = {tutorialScreenViewModel.setPageIndex(2)}
            ) {
                SwitchCard(
                    desc = "Enable/disable the color change",
                    isChecked = tutorialScreenViewModel.isColorEnabled,
                    onCheckedChange = {
                        if (it) {
                            tutorialScreenViewModel.saveColorTheme(1)
                        } else {
                            tutorialScreenViewModel.saveColorTheme(0)
                        }
                        tutorialScreenViewModel.isColorEnabled = it
                    }
                )
                SwitchCard(
                    desc = "Use yellow instead of red (for color-blind)",
                    isChecked = tutorialScreenViewModel.isYellowEnabled,
                    onCheckedChange = {
                        if (it) {
                            tutorialScreenViewModel.saveColorTheme(2)
                        } else {
                            tutorialScreenViewModel.saveColorTheme(1)
                        }
                        tutorialScreenViewModel.isYellowEnabled = it
                    },
                    isEnabled = tutorialScreenViewModel.isColorEnabled
                )
            }
            ReviewCard(
                title = "Toast message",
                onAuthClick = {tutorialScreenViewModel.setPageIndex(3)}
            ) {
                RadioButtonGroup(
                    desc = "When to show the toast message?",
                    options = options,
                    selectedOption = tutorialScreenViewModel.messageFrequency,
                    onOptionSelected = {
                        tutorialScreenViewModel.saveMessageFrequency(it)
                    }
                )
            }
            ReviewCard(
                title = "Animation",
                onAuthClick = {tutorialScreenViewModel.setPageIndex(4)}
            ) {
                RadioButtonGroup(
                    desc = "When to show the animation?",
                    options = options,
                    selectedOption = tutorialScreenViewModel.animationFrequency,
                    onOptionSelected = {
                        tutorialScreenViewModel.saveAnimationFrequency(it)
                    }
                )
                RadioButtonGroup(
                    desc = "Which animation to show?",
                    options = listOf("Blinking", "Circling"),
                    selectedOption = tutorialScreenViewModel.selectedAnimation,
                    isEnabled = (tutorialScreenViewModel.animationFrequency != "Never/disabled"),
                    onOptionSelected = {
                        tutorialScreenViewModel.saveSelectedAnimation(it)
                    }
                )
            }
            ReviewCard(
                title = "Sound",
                onAuthClick = {tutorialScreenViewModel.setPageIndex(5)}
            ) {
                RadioButtonGroup(
                    desc = "When to play the sound?",
                    options = options,
                    selectedOption = if (tutorialScreenViewModel.checkRingerMode() == 2) {
                        tutorialScreenViewModel.soundFrequency
                    } else options[2],
                    isEnabled = (tutorialScreenViewModel.checkRingerMode() == 2),
                    onOptionSelected = {
                        tutorialScreenViewModel.saveSoundFrequency(it)
                    }
                )
            }
            ReviewCard(
                title = "Vibration",
                onAuthClick = {tutorialScreenViewModel.setPageIndex(6)}
            ) {
                RadioButtonGroup(
                    desc = "When to play the vibration?",
                    options = options,
                    selectedOption = if (tutorialScreenViewModel.checkRingerMode() != 0) {
                        tutorialScreenViewModel.vibrationFrequency
                    } else options[2],
                    isEnabled = (tutorialScreenViewModel.checkRingerMode() != 0),
                    onOptionSelected = {
                        tutorialScreenViewModel.saveVibrationFrequency(it)
                    }
                )
            }
        },
    )
    val currentPageIndex by tutorialScreenViewModel.currentPageIndex

    TutorialPageTemplate(
        page = tutorialPages[currentPageIndex],
        onPreviousClick = {
            if (currentPageIndex > 0) tutorialScreenViewModel.setPageIndex(currentPageIndex - 1)
        },
        onNextClick = {
            if (currentPageIndex < tutorialPages.size - 1) tutorialScreenViewModel.setPageIndex(
                currentPageIndex + 1
            )
            else navController.navigate("home")
        },
        isFirstPage = currentPageIndex == 0,
        isLastPage = currentPageIndex == tutorialPages.size - 1
    )

}

@Composable
fun TableContent() {
    // Sample data for the table
    val tableData = listOf(
        Pair("99", "0.5%"),
        Pair("64", "1%"),
        Pair("23", "5%"),
        Pair("13", "10%"),
        Pair("8", "15%"),
        Pair("5", "20%"),
        Pair("4", "25%"),
        Pair("3", "30%"),
        Pair("2", "40%"),
        Pair("1", "50%")
    )

    // Column to display table rows
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        // Table header
        TableRow(
            header = true,
            duration = "Duration (minute)",
            percentage = "% above the duration"
        )
        // Table rows
        tableData.forEach { (duration, percentage) ->
            TableRow(
                header = false,
                duration = duration,
                percentage = percentage
            )
        }
    }
}

@Composable
fun TableRow(header: Boolean, duration: String, percentage: String) {
    val borderColor = MaterialTheme.colorScheme.outline
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .border(BorderStroke(1.dp, borderColor)),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .border(BorderStroke(1.dp, Color.Black))
                .padding(2.dp)
        ) {
            Text(
                text = duration,
                style = if (header) MaterialTheme.typography.bodyLarge else MaterialTheme.typography.bodyMedium,
                fontSize = 14.sp,
                modifier = Modifier
                    .padding(horizontal = 8.dp)
                    .align(Alignment.CenterEnd)
            )
        }
        Box(
            modifier = Modifier
                .weight(1f)
                .border(BorderStroke(1.dp, borderColor))
                .padding(2.dp)
        ) {
            Text(
                text = percentage,
                style = if (header) MaterialTheme.typography.bodyLarge else MaterialTheme.typography.bodyMedium,
                fontSize = 14.sp,
                modifier = Modifier
                    .padding(horizontal = 8.dp)
                    .align(Alignment.CenterEnd)
            )
        }
    }
}


