package com.jzheng.timer.navigation

import android.app.Application
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.jzheng.timer.R
import com.jzheng.timer.data.TutorialPage
import com.jzheng.timer.ui.ButtonCard
import com.jzheng.timer.ui.InputButtonCard
import com.jzheng.timer.ui.RadioButtonGroup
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
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = page.title,
                        style = MaterialTheme.typography.headlineSmall,
                        modifier = Modifier.padding(bottom = 16.dp)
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
    val tutorialPages = listOf(
        TutorialPage(
            title = "More noticeable features",
            description = stringResource(R.string.intro_features),
            isNextEnabled = true
        ) {},
        TutorialPage(
            title = "Color change",
            description = stringResource(R.string.color_change),
            isNextEnabled = tutorialScreenViewModel.isColorTested
        ) {
            ButtonCard(
                desc = "Change the icon to red",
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
                    tutorialScreenViewModel.saveColorTheme(it)
                }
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
                selectedOption = tutorialScreenViewModel.messageFrequency
            ) {
                tutorialScreenViewModel.saveMessageFrequency(it)
            }
        },
        TutorialPage(
            title = "Animation",
            description = stringResource(id = R.string.animation),
            isNextEnabled = tutorialScreenViewModel.isAnimationTested
        ) {
            ButtonCard(
                desc = "Show an animation",
                onAuthClick = {
                    tutorialScreenViewModel.testAnimation()
                    tutorialScreenViewModel.isAnimationTested = true
                },
                buttonText = "Test"
            )
            Text("Advanced animation settings")
            RadioButtonGroup(
                desc = "When to show the animation?",
                options = options,
                selectedOption = tutorialScreenViewModel.animationFrequency
            ) {
                tutorialScreenViewModel.saveAnimationFrequency(it)
            }
        },
        TutorialPage(
            title = "Sound",
            description = stringResource(R.string.play_sound),
            isNextEnabled = tutorialScreenViewModel.isSoundTested
        ) {
            ButtonCard(
                desc = "Play a sound",
                onAuthClick = {
                    tutorialScreenViewModel.testSound()
                    tutorialScreenViewModel.isSoundTested = true
                },
                buttonText = "Test"
            )
            RadioButtonGroup(
                desc = "When to play the sound?",
                options = options,
                selectedOption = tutorialScreenViewModel.soundFrequency
            ) {
                tutorialScreenViewModel.saveSoundFrequency(it)
            }
        },
        TutorialPage(
            title = "Vibration",
            description = stringResource(R.string.play_vib),
            isNextEnabled = tutorialScreenViewModel.isVibrationTested
        ) {
            ButtonCard(
                desc = "Play a vibration",
                onAuthClick = {
                    tutorialScreenViewModel.testVibration()
                    tutorialScreenViewModel.isVibrationTested = true
                },
                buttonText = "Test"
            )
            RadioButtonGroup(
                desc = "When to play the vibration?",
                options = options,
                selectedOption = tutorialScreenViewModel.vibrationFrequency
            ) {
                tutorialScreenViewModel.saveVibrationFrequency(it)
            }
        },
        TutorialPage(
            title = "Threshold of session length",
            description = stringResource(R.string.threshold),
            isNextEnabled = tutorialScreenViewModel.isThresholdSet
        ) {

            Image(
                painter = painterResource(id = R.drawable.duration_demo),
                contentDescription = "Duration demo",

                )
            SwitchCard(
                desc = "Turn the threshold on/off",
                onCheckedChange = { },
                isChecked = true
            )
            InputButtonCard(
                value = tutorialScreenViewModel.thresholdInMinute,
                label = "The threshold",
                onValueChange = { tutorialScreenViewModel.thresholdInMinute = it },
                onAuthClick = {
                    tutorialScreenViewModel.saveThresholdInMinute()
                    tutorialScreenViewModel.isThresholdSet = true
                },
                buttonText = "Save"
            )
        },
        TutorialPage(
            title = "Review",
            description = stringResource(R.string.review),
            isNextEnabled = true
        ) {},
    )

    var currentPageIndex by remember { mutableIntStateOf(0) }

    TutorialPageTemplate(
        page = tutorialPages[currentPageIndex],
        onPreviousClick = {
            if (currentPageIndex > 0) currentPageIndex--
        },
        onNextClick = {
            if (currentPageIndex < tutorialPages.size - 1) currentPageIndex++
            else navController.navigate("home")
        },
        isFirstPage = currentPageIndex == 0,
        isLastPage = currentPageIndex == tutorialPages.size - 1
    )
}