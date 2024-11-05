package com.jzheng.timer.ui.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import com.jzheng.timer.data.SurveyContainer
import com.jzheng.timer.data.survey1
import com.jzheng.timer.ui.theme.TimerTheme

@Composable
fun SurveyScreen1(
    navController: NavHostController,
    viewModel: SharedViewModel
) {
    TimerTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
//            color = MaterialTheme.colorScheme.surfaceVariant
        ) {
            SurveyContainer(
                survey = survey1,
                navController = navController
            )
        }
    }
}





