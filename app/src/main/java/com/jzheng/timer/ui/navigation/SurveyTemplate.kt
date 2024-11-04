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
    val title: String = "Reflect on your experience with trying to control your phone usage in the last week, and rate your agreement with the following statements.",
    val questions: List<String>,
    val options: List<String> = SurveyTemplates.agreementOptions
)

// Create your survey pages
val autonomySurvey = SurveyPage(
    questions = listOf(
        "I was free to decide how I wanted to control my phone usage.",
        "I could control my phone usage in my own way.",
        "I only control my phone usage because I have to.",
        "I control my phone usage because other people want me to.",
        "I will feel guilty if I don't control my phone usage."
    )
)

val competenceSurvey = SurveyPage(
    questions = listOf(
        "My phone control abilities have improved in the last week.",
        "I am good at controlling my phone usage.",
        "I feel confident in my ability to control my phone usage.",
        "I find controlling my phone usage too challenging. (-)",
        "I find it too difficult to control my phone usage regularly."
    )
)

val amotivationSurvey = SurveyPage(
    questions = listOf(
        "I try to control my phone usage, but I question why I continue to do so",
        "I attempt to control my phone usage, but I wonder what the point is",
        "I try to control my phone usage, but I don't see why I should keep bothering with it"
    )
)

val externalRegulationSurvey = SurveyPage(
    questions = listOf(
        "Other people will be upset if I don't control my phone usage",
        "I control my phone usage because others will not be pleased with me if I don't",
        "I feel under pressure from others to control my phone usage"
    )
)

val introjectedRegulationSurvey = SurveyPage(
    questions = listOf(
        "I would feel bad about myself if I quit trying to control my phone usage",
        "I would feel guilty if I stopped controlling my phone usage",
        "I would feel like a failure if I gave up on controlling my phone usage"
    )
)

val identifiedRegulationSurvey = SurveyPage(
    questions = listOf(
        "Controlling my phone usage is a sensible thing to do",
        "The benefits of controlling my phone usage are important to me",
        "Controlling my phone usage is a good way to achieve what I need right now"
    )
)

val integratedRegulationSurvey = SurveyPage(
    questions = listOf(
        "I control my phone usage because it reflects the essence of who I am",
        "Controlling my phone usage is consistent with my deepest principles",
        "I control my phone usage because it expresses my values"
    )
)

val intrinsicMotivationSurvey = SurveyPage(
    questions = listOf(
        "I control my phone usage because it is enjoyable",
        "I think controlling my phone usage is an interesting activity",
        "Controlling my phone usage is fun"
    )
)
val ambientDisplayQuestions = listOf(
    "The app is useful for controlling my time spent on my phone.",
    "The app is easily perceivable.",
    "The app is easily noticeable during use.",
    "The app distracts me from my main task.",
    "The app is visually appealing."
)

val ambientDisplaySurveyWeek2 = SurveyPage(
    title = "Please rate the following aspects of the number in the status bar.",
    questions = ambientDisplayQuestions
)

val ambientDisplaySurveyWeek3 = SurveyPage(
    title = "Please rate the following aspects of the number in the status bar and those attention signals (e.g., color change, animation, message, sound, and vibration).",
    questions = ambientDisplayQuestions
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
