package com.jzheng.timer.ui.navigation

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.jzheng.timer.R
import com.jzheng.timer.ui.InputCard
import com.jzheng.timer.ui.defaultPadding
import com.jzheng.timer.ui.theme.TimerTheme

@Composable
fun SurveyScreen1(
    navController: NavHostController,
    viewModel: SharedViewModel
) {
    val url = stringResource(id = R.string.url_survey1)
    val context = LocalContext.current
    TimerTheme {
        Scaffold { paddingValues ->
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(defaultPadding * 2),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(
                        text = stringResource(R.string.survey1_instruction),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    Text(
                        text = "Survey 1",
                        style = TextStyle(textDecoration = TextDecoration.Underline),
                        fontSize = 18.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .clickable {
                                try {
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                    context.startActivity(intent)
                                } catch (e: Exception) {
                                    // Handle the exception when no Activity can handle the Intent
                                }
                            }
                    )
                    Spacer(modifier = Modifier.height(defaultPadding))
                    InputCard(
                        desc = "Confirmation code",
                        value = viewModel.survey1ConfirmCode,
                        onValueChange = { viewModel.survey1ConfirmCode = it },
                        label = ""
                    )

                    val isValidInput =
                        viewModel.survey1ConfirmCode.length == 9 && viewModel.survey1ConfirmCode.all { it.isDigit() }

                    Button(
                        onClick = {
                            viewModel.isSurvey1Completed = true
                            navController.navigate("home")
                        },
                        enabled = isValidInput
                    ) {
                        Text(text = "Confirm")
                    }
                }

            }
        }

    }
}
