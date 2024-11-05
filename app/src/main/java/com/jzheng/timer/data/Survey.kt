package com.jzheng.timer.data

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
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHost
import androidx.navigation.NavHostController
import com.jzheng.timer.ui.defaultPadding
import com.jzheng.timer.ui.navigation.ExpandableSurveyQuestion
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch


// First, let's create a data structure to represent a multi-page survey
data class Survey(
    val id: Int,
    val pages: List<SurveyPage>
)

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
    val title: String = "Reflect on your experience with controlling your phone usage in the last week, and rate your agreement with the following statements.",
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

val motivationSurvey1 = SurveyPage(
    questions = listOf(
        "Other people will be upset if I don't control my phone usage",
        "I control my phone usage because others will not be pleased with me if I don't",
        "I feel under pressure from others to control my phone usage",
        "I would feel bad about myself if I quit trying to control my phone usage"
    )
)

val motivationSurvey2 = SurveyPage(
    questions = listOf(
        "I would feel guilty if I stopped controlling my phone usage",
        "I would feel like a failure if I gave up on controlling my phone usage",
        "Controlling my phone usage is a sensible thing to do",
        "The benefits of controlling my phone usage are important to me"
    )
)

val motivationSurvey3 = SurveyPage(
    questions = listOf(
        "Controlling my phone usage is a good way to achieve what I need right now",
        "I control my phone usage because it reflects the essence of who I am",
        "Controlling my phone usage is consistent with my deepest principles",
        "I control my phone usage because it expresses my values"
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


// Create the four surveys
val survey1 = Survey(
    id = 1,
    pages = listOf(
        autonomySurvey,
        competenceSurvey,
        motivationSurvey1,
        motivationSurvey2,
        motivationSurvey3
    )
)

val survey2 = Survey(
    id = 2,
    pages = listOf(
        autonomySurvey,
        competenceSurvey,
        motivationSurvey1,
        motivationSurvey2,
        motivationSurvey3
    )
)

val survey3 = Survey(
    id = 3,
    pages = listOf(
        autonomySurvey,
        competenceSurvey,
        motivationSurvey1,
        motivationSurvey2,
        motivationSurvey3,
        ambientDisplaySurveyWeek2
    )
)

val survey4 = Survey(
    id = 4,
    pages = listOf(
        autonomySurvey,
        competenceSurvey,
        motivationSurvey1,
        motivationSurvey2,
        motivationSurvey3,
        ambientDisplaySurveyWeek3  // Using week 3 version with all signals
    )
)

// Reusable composable for any survey page
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SurveyPageScreen(
    surveyPage: SurveyPage,
    currentPageIndex: Int,
    totalPages: Int,
    onPreviousClick: () -> Unit = {},
    onNextClick: () -> Unit = {},
    onComplete: (List<String?>) -> Unit = {},
    showPreviousButton: Boolean = true
) {
    val coroutineScope = rememberCoroutineScope()
    val scrollState = rememberScrollState()
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    val questions = remember(surveyPage.questions) {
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

    val isNextEnabled = questions.all { it.selectedOption != null }
    val progressPercent = ((currentPageIndex.toFloat() / totalPages) * 100).toInt()

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection), // Add this line
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            TopAppBar(
                title = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = defaultPadding)
                    ) {
                        LinearProgressIndicator(
                            progress = { currentPageIndex.toFloat() / totalPages },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                        )

                        Text(
                            text = "$progressPercent% Survey Completion",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = defaultPadding)
                        )
                    }
                },
                scrollBehavior = scrollBehavior, // Add this line
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(paddingValues)
                .padding(horizontal = defaultPadding * 2),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = surveyPage.title,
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
                            questions[index] = question.copy(selectedOption = option)

                            coroutineScope.launch {
                                delay(300)
                                questions[index] = questions[index].copy(isExpanded = false)

                                if (index < questions.size - 1) {
                                    questions[index + 1] =
                                        questions[index + 1].copy(isExpanded = true)
                                } else {
                                    onComplete(questions.map { it.selectedOption })
                                }
                            }
                        },
                        showDivider = index < questions.size - 1
                    )
                }
            }

            Spacer(modifier = Modifier.height(defaultPadding * 2))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (showPreviousButton) {
                    Button(
                        onClick = onPreviousClick,
                    ) {
                        Text("Previous")
                    }
                }

                Button(
                    onClick = {
                        if (isNextEnabled) {
                            onNextClick()
                        }
                    },
                    enabled = isNextEnabled
                ) {
                    Text("Next")
                }
            }
        }
    }
}

// Composable to handle multi-page surveys
@Composable
fun MultiPageSurvey(
    survey: Survey,
    currentPageIndex: Int,
    onPageComplete: (Int, List<String?>) -> Unit,
    onSurveyComplete: (List<List<String?>>) -> Unit,
    navController: NavHostController
) {
    SurveyPageScreen(
        surveyPage = survey.pages[currentPageIndex],
        currentPageIndex = currentPageIndex,
        totalPages = survey.pages.size,
        onPreviousClick = {
            if (currentPageIndex > 0) {
                onPageComplete(currentPageIndex - 1, emptyList())
            }
        },
        onNextClick = {
            if (currentPageIndex < survey.pages.size - 1) {
                onPageComplete(currentPageIndex + 1, emptyList())
            } else {
                onSurveyComplete(emptyList())
            }
        },
        showPreviousButton = currentPageIndex > 0
    )
}

// Example usage in your app:
@Composable
fun SurveyContainer(
    survey: Survey,
    navController: NavHostController
) {
    var currentPage by remember { mutableIntStateOf(0) }
    val responses = remember {
        mutableStateMapOf<Int, List<String?>>() // Store responses per page
    }
    MultiPageSurvey(
        survey = survey,
        currentPageIndex = currentPage,
        onPageComplete = { newPageIndex, pageResponses ->
            // Store responses for current page
            responses[currentPage] = pageResponses
            // Update current page
            currentPage = newPageIndex
        },
        onSurveyComplete = {
            // Get all responses in order
            val allResponses = (0 until survey.pages.size)
                .mapNotNull { responses[it] }
            navController.navigate("home")
        },
        navController = navController
    )
}

