package com.jzheng.timer.ui.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.jzheng.timer.data.Survey
import com.jzheng.timer.data.SurveyTemplates.survey1
import com.jzheng.timer.data.SurveyTemplates.survey2
import com.jzheng.timer.data.SurveyTemplates.survey3
import com.jzheng.timer.data.SurveyTemplates.survey4
import com.jzheng.timer.ui.theme.TimerTheme

@Composable
fun SurveyContainer(
    survey: Survey,
    navController: NavHostController,
    viewModel: SurveyViewModel = viewModel()
) {
    val context = LocalContext.current

    MultiPageSurvey(
        survey = survey,
        responses = viewModel.responses,
        currentPageIndex = viewModel.currentPage,
        surveyId = survey.id,
        onPageComplete = { newPageIndex, pageResponses ->
            viewModel.onPageComplete(newPageIndex, pageResponses)
        },
        onSurveyComplete = {
            viewModel.submitSurvey(survey, context) {
                navController.navigate("home")
            }
        },
    )
}

@Composable
fun SurveyScreen1(
    navController: NavHostController,
) {
    TimerTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
        ) {
            SurveyContainer(
                survey = survey1,
                navController = navController
            )
        }
    }
}

@Composable
fun SurveyScreen2(
    navController: NavHostController,
) {
    TimerTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
        ) {
            SurveyContainer(
                survey = survey2,
                navController = navController
            )
        }
    }
}

@Composable
fun SurveyScreen3(
    navController: NavHostController,
) {
    TimerTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
        ) {
            SurveyContainer(
                survey = survey3,
                navController = navController
            )
        }
    }
}

@Composable
fun SurveyScreen4(
    navController: NavHostController,
) {
    TimerTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
        ) {
            SurveyContainer(
                survey = survey4,
                navController = navController
            )
        }
    }
}
