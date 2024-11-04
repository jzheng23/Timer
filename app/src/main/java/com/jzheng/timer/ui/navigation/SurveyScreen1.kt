package com.jzheng.timer.ui.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.jzheng.timer.R
import com.jzheng.timer.data.SurveyContainer
import com.jzheng.timer.data.SurveyQuestion
import com.jzheng.timer.data.survey1
import com.jzheng.timer.ui.defaultPadding
import com.jzheng.timer.ui.theme.TimerTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SurveyScreen1(
    navController: NavHostController,
    viewModel: SharedViewModel
) {
    TimerTheme {
        Scaffold { paddingValues ->
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(paddingValues),
            ) {
                SurveyContainer(survey1)
            }
        }
    }
}

@Composable
fun SurveyScreen01(
    navController: NavHostController,
    viewModel: SharedViewModel
) {
    val delay = 300L
    val coroutineScope = rememberCoroutineScope()
    val questions = remember {
        mutableStateListOf(
            *listOf(
                "I was free to decide how I wanted to control my phone usage.",
                "I could control my phone usage in my own way.",
                "The choices I made while controlling my phone usage influenced what happened.",
                "I only control my phone usage because I have to.",
                "I control my phone usage because other people want me to.",
                "I will feel guilty if I don't control my phone usage."
            ).mapIndexed { index, text ->
                SurveyQuestion(text, isExpanded = index == 0)
            }.toTypedArray()
        )
    }
    TimerTheme {
        Scaffold { paddingValues ->
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(paddingValues),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = defaultPadding * 2, vertical = defaultPadding / 2),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Top,
                ) {
                    Text(
                        text = stringResource(R.string.instruction_survey2),
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(bottom = defaultPadding * 2)
                    )

                    questions.forEachIndexed { index, question ->
                        ExpandableSurveyQuestion(
                            question = question,
                            onExpandToggle = {
                                questions[index] = question.copy(isExpanded = !question.isExpanded)
                            },
                            onOptionSelected = { option ->
                                // Collapse current question
                                questions[index] = question.copy(
                                    selectedOption = option
                                )

                                coroutineScope.launch {
                                    delay(delay) // 500ms = half second
                                    questions[index] = questions[index].copy(isExpanded = false)

                                    // Expand next question if available
                                    if (index < questions.size - 1) {
                                        questions[index + 1] =
                                            questions[index + 1].copy(isExpanded = true)
                                    }
                                }
                            },
                            showDivider = index < questions.size - 1
                        )
                    }


                    Button(
                        onClick = {
                            viewModel.isSurvey1Completed = true
                            navController.navigate("home")
                        },
                    ) {
                        Text(text = "Confirm")
                    }
                }

            }
        }
    }
}

@Composable
fun ExpandableSurveyQuestion(
    question: SurveyQuestion,
    onExpandToggle: () -> Unit,
    onOptionSelected: (String) -> Unit,
    showDivider: Boolean
) {
    Column(modifier = Modifier.padding(vertical = defaultPadding / 2)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onExpandToggle)
                .padding(vertical = defaultPadding / 2),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = question.text,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = if (question.isExpanded)
                    Icons.Default.KeyboardArrowUp
                else
                    Icons.Default.KeyboardArrowDown,
                contentDescription = if (question.isExpanded) "Collapse" else "Expand"
            )
        }

        // Show selected option when collapsed
        if (!question.isExpanded && question.selectedOption != null) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                shape = RoundedCornerShape(8.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = "Selected",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(end = 12.dp)
                    )
                    Text(
                        text = question.selectedOption!!,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = question.isExpanded,
            enter = expandVertically(),
            exit = shrinkVertically()
        ) {
            Column {
                question.options.forEach { option ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(4.dp)
                            )
                            .clickable { onOptionSelected(option) }
                            .padding(vertical = 0.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = question.selectedOption == option,
                            onClick = { onOptionSelected(option) }
                        )
                        Text(
                            text = option,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                }
            }
        }
        if (showDivider) {
            HorizontalDivider(
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)
            )
        }
    }
}

//@Preview(showBackground = true)
//@Composable
//fun SurveyScreen1Preview() {
//    SurveyScreen1(navController = NavHostController(LocalContext.current))
//}

