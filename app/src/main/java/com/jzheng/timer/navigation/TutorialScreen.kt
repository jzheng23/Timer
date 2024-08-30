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
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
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
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                    Text(
                        text = page.description,
                        style = MaterialTheme.typography.bodyMedium
                    )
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
        TutorialPage("Welcome", "This is the first page of the tutorial."),
        TutorialPage("Features", "Here are some key features of our app."),
        TutorialPage("Get Started", "Let's get started with using the app!")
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