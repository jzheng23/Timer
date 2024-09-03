package com.jzheng.timer.navigation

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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.jzheng.timer.R
import com.jzheng.timer.data.TutorialPage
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
        ){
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
    val tutorialPages = listOf(
        TutorialPage("More noticeable features", stringResource(R.string.intro_features)){},
        TutorialPage("Color change", stringResource(R.string.color_change)){},
        TutorialPage("Toast message", stringResource(R.string.toast_message_test)){},
        TutorialPage("Animation", stringResource(R.string.animation)){},
        TutorialPage("Sound", stringResource(R.string.play_sound) ){},
        TutorialPage("Vibration", stringResource(R.string.play_vib)){},
        TutorialPage("Threshold of session length", stringResource(R.string.threshold)){},
        TutorialPage("Review", stringResource(R.string.review)){},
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