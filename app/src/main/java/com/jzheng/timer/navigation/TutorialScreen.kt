package com.jzheng.timer.navigation

import android.app.Application
import android.webkit.WebView
import android.webkit.WebViewClient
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
import androidx.compose.ui.viewinterop.AndroidView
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
                        enabled = !isLastPage
                    ) {
                        Text("Next")
                    }
                }
            }
        }
    }
}

@Composable
fun TutorialScreen(navController: NavController) {
    val options = listOf(
        "Only once at the threshold",
        "Every minute after the threshold",
        "Never/disabled"
    )
    val tutorialScreenViewModel = viewModel<TutorialScreenViewModel>(
        factory = TutorialScreenViewModelFactory(LocalContext.current.applicationContext as Application)
    )
    val tutorialPages = listOf(
        TutorialPage("More noticeable features", stringResource(R.string.intro_features)) {},
        TutorialPage("Color change", stringResource(R.string.color_change)) {
            ButtonCard(
                desc = "Change the icon to red",
                onAuthClick = { /*TODO*/ },
                buttonText = "Test"
            )
            SwitchCard(
                desc = "Enable/disable the color change",
                isChecked = true,
                onCheckedChange = {}
            )
        },
        TutorialPage("Toast message", stringResource(R.string.toast_message_test)) {
            ButtonCard(
                desc = "Show a toast message",
                onAuthClick = { /*TODO*/ },
                buttonText = "Test"
            )
            RadioButtonGroup(
                desc = "When to show the toast message?",
                options = options,
                selectedOption = options[0]
            ) {}
        },
        TutorialPage("Animation", stringResource(R.string.animation)) {
            ButtonCard(
                desc = "Show an animation",
                onAuthClick = { /*TODO*/ },
                buttonText = "Test"
            )
            Text("Advanced animation settings")
            RadioButtonGroup(
                desc = "When to show the animation?",
                options = options,
                selectedOption = options[0]
            ) {}
        },
        TutorialPage("Sound", stringResource(R.string.play_sound)) {
            ButtonCard(
                desc = "Play a sound",
                onAuthClick = { /*TODO*/ },
                buttonText = "Test"
            )
            RadioButtonGroup(
                desc = "When to play the sound?",
                options = options,
                selectedOption = options[0]
            ) {}
        },
        TutorialPage("Vibration", stringResource(R.string.play_vib)) {
            ButtonCard(
                desc = "Play a vibration",
                onAuthClick = { /*TODO*/ },
                buttonText = "Test"
            )
            RadioButtonGroup(
                desc = "When to play the vibration?",
                options = options,
                selectedOption = options[0]
            ) {}
        },
        TutorialPage("Threshold of session length", stringResource(R.string.threshold)) {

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
                    tutorialScreenViewModel.saveThresholdInMinute(


                    )
                },
                buttonText = "Save"
            )
        },
        TutorialPage("Review", stringResource(R.string.review)) {},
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