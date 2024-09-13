package com.jzheng.timer.navigation

import android.app.Application
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.runtime.getValue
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
import com.jzheng.timer.ui.theme.TimerTheme

@Composable
fun TutorialPageTemplate(
    title: String,
    description: String,
    isNextEnabled: Boolean,
    content: @Composable () -> Unit,
    onPreviousClick: () -> Unit,
    onNextClick: () -> Unit,
    isFirstPage: Boolean,
    showNavigationButtons: Boolean = true,
    navController: NavController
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
                        text = title,
                        style = MaterialTheme.typography.headlineSmall,
                        modifier = Modifier.padding(bottom = 16.dp),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodyLarge
                    )
                    content()
                }

                if (showNavigationButtons) {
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
                            enabled = isNextEnabled
                        ) {
                            Text("Next")
                        }
                    }
                } else {
                    // Show Home button if `showNavigationButtons` is false
                    Button(
                        onClick = {navController.navigate("review")},
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Home")
                    }
                }
            }
        }
    }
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

@Composable
fun IntroPage(
    viewModel: SharedViewModel,
    onPreviousClick: () -> Unit,
    onNextClick: () -> Unit
){
    TutorialPageTemplate(
        title = "More noticeable features",
        description = stringResource(R.string.intro_features),
        isNextEnabled = true,
        onPreviousClick = onPreviousClick,
        onNextClick = onNextClick,
        isFirstPage = true // This is now the first page in the tutorial flow
    ) {
        // ... existing content ...
    }
}

@Composable
fun ThresholdPage(
    viewModel: SharedViewModel,
    onPreviousClick: () -> Unit,
    onNextClick: () -> Unit
) {
    TutorialPageTemplate(
        title = "Threshold of session length",
        description = stringResource(R.string.threshold),
        isNextEnabled = true,
        onPreviousClick = onPreviousClick,
        onNextClick = onNextClick,
        isFirstPage = true // This is now the first page in the tutorial flow
    ) {
        // ... existing content ...
    }
}

@Composable
fun ColorChangePage(
    viewModel: SharedViewModel,
    onPreviousClick: () -> Unit,
    onNextClick: () -> Unit
) {
    TutorialPageTemplate(
        title = "Color change",
        description = stringResource(R.string.color_change),
        isNextEnabled = viewModel.isColorTested.value,
        onPreviousClick = onPreviousClick,
        onNextClick = onNextClick,
        isFirstPage = false
    ) {
        // ... existing content ...
    }
}

@Composable
fun MessagePage(
    viewModel: SharedViewModel,
    onPreviousClick: () -> Unit,
    onNextClick: () -> Unit
) {
    TutorialPageTemplate(
        title = "Toast message",
        description = stringResource(R.string.toast_message_test),
        isNextEnabled = viewModel.isMessageTested.value,
        onPreviousClick = onPreviousClick,
        onNextClick = onNextClick,
        isFirstPage = false
    ) {
        // ... existing content ...
    }
}

@Composable
fun AnimationPage(
    viewModel: SharedViewModel,
    onPreviousClick: () -> Unit,
    onNextClick: () -> Unit
) {
    TutorialPageTemplate(
        title = "Animation",
        description = stringResource(R.string.animation),
        isNextEnabled = viewModel.isAnimationTested.value,
        onPreviousClick = onPreviousClick,
        onNextClick = onNextClick,
        isFirstPage = false
    ) {
        // ... existing content ...
    }
}

@Composable
fun SoundPage(
    viewModel: SharedViewModel,
    onPreviousClick: () -> Unit,
    onNextClick: () -> Unit
) {
    TutorialPageTemplate(
        title = "Sound",
        description = stringResource(R.string.play_sound),
        isNextEnabled = viewModel.isSoundTested.value,
        onPreviousClick = onPreviousClick,
        onNextClick = onNextClick,
        isFirstPage = false
    ) {
        // ... existing content ...
    }
}

@Composable
fun VibrationPage(
    viewModel: SharedViewModel,
    onPreviousClick: () -> Unit,
    onNextClick: () -> Unit
) {
    TutorialPageTemplate(
        title = "Vibration",
        description = stringResource(R.string.play_vib),
        isNextEnabled = viewModel.isVibrationTested.value,
        onPreviousClick = onPreviousClick,
        onNextClick = onNextClick,
        isFirstPage = false
    ) {
        // ... existing content ...
    }
}