package com.jzheng.timer.ui.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.jzheng.timer.data.SurveyQuestion
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Define the template for survey options
object SurveyTemplates {
    val agreementOptions = listOf(
        "Strongly disagree",
        "Somewhat disagree",
        "Neither agree nor disagree",
        "Somewhat agree",
        "Strongly agree"
    )
}

// Define a data class for a survey page
data class SurveyPage(
    val title: String,
    val questions: List<String>,
    val options: List<String> = SurveyTemplates.agreementOptions
)

// Create your survey pages
val autonomySurvey = SurveyPage(
    title = "Reflect on your experience with trying to control your phone usage in the last week, and rate your agreement with the following statements.",
    questions = listOf(
        "I was free to decide how I wanted to control my phone usage.",
        "I could control my phone usage in my own way.",
        "The choices I made while controlling my phone usage influenced what happened.",
        "I only control my phone usage because I have to.",
        "I control my phone usage because other people want me to.",
        "I will feel guilty if I don't control my phone usage."
    )
)

val competenceSurvey = SurveyPage(
    title = "Reflect on your experience with trying to control your phone usage in the last week, and rate your agreement with the following statements.",
    questions = listOf(
        "My phone control abilities have improved in the last week.",
        "I am good at controlling my phone usage.",
        "I feel very capable and effective when controlling my phone usage.",
        "I feel confident in my ability to control my phone usage.",
        "I find controlling my phone usage too challenging. (-)",
        "I find it too difficult to control my phone usage regularly."
    )
)


// Reusable composable for any survey page
@Composable
fun SurveyPageScreen(
    surveyPage: SurveyPage,
    onComplete: (List<String?>) -> Unit = {}
) {
    val coroutineScope = rememberCoroutineScope()

    val questions = remember {
        mutableStateListOf(
            *surveyPage.questions.mapIndexed { index, text ->
                SurveyQuestion(
                    text = text,
                    options = surveyPage.options,
                    isExpanded = index == 0
                )
            }.toTypedArray()
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = surveyPage.title,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        questions.forEachIndexed { index, question ->
            ExpandableSurveyQuestion(
                question = question,
                onExpandToggle = {
                    questions[index] = question.copy(isExpanded = !question.isExpanded)
                },
                onOptionSelected = { option ->
                    questions[index] = question.copy(selectedOption = option)

                    coroutineScope.launch {
                        delay(500)
                        questions[index] = questions[index].copy(isExpanded = false)

                        if (index < questions.size - 1) {
                            questions[index + 1] = questions[index + 1].copy(isExpanded = true)
                        } else {
                            // If it's the last question, notify completion
                            onComplete(questions.map { it.selectedOption })
                        }
                    }
                },
                showDivider = index < questions.size - 1
            )
        }
    }
}
