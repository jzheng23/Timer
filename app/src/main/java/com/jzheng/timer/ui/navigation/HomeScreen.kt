package com.jzheng.timer.ui.navigation

import android.app.Application
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.jzheng.timer.R
import com.jzheng.timer.ui.defaultPadding


@Composable
fun HomeScreen(
    navController: NavHostController,
    viewModel: SharedViewModel
) {
//    val isTester = false
    var showDialog by remember { mutableStateOf(false) }

    val context2 = LocalContext.current.applicationContext as Application
    val sharedPrefsViewModel: SharedPrefsViewModel = viewModel(
        factory = SharedPrefsViewModelFactory(context2)
    )

    val userId by sharedPrefsViewModel.userId.observeAsState("")
    val isTester by sharedPrefsViewModel.isTester.observeAsState(false)
    Log.d("userId home", "UID is $userId, and tester? $isTester")
    if (userId == "") navController.navigate("login")

    Scaffold { paddingValues ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
        ) {

            if (showDialog) {
                AlertDialog(
                    onDismissRequest = { showDialog = false },
                    title = {
                        Text("About the tutorial")
                    },
                    text = {
                        Text(stringResource(R.string.tutorial_confirm))
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                showDialog = false
                                navController.navigate("intro")
                            }
                        ) {
                            Text("I'm ready")
                        }
                    },
                    dismissButton = {
                        Button(
                            onClick = {
                                showDialog = false
                            }
                        ) {
                            Text("Not yet")
                        }
                    }
                )
            }
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .fillMaxSize()
                    .padding(defaultPadding * 2),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize(),
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = "Day " + viewModel.dayCountInWeek.toString(),
                        style = MaterialTheme.typography.headlineSmall,
                        modifier = Modifier.padding(bottom = defaultPadding * 2),
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = "Week " + viewModel.weekCount.toString(),
                        style = MaterialTheme.typography.headlineSmall,
                        modifier = Modifier.padding(bottom = defaultPadding * 2),
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = viewModel.instructionText,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(bottom = defaultPadding * 2),
                        textAlign = TextAlign.Center
                    )

                    Column(
                        horizontalAlignment = Alignment.Start,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = defaultPadding)

                    ) {

                        WeekRow(
                            text = "Week 1",
                            checkedItems = generateWeekData(viewModel.dayCount, 0)
                        )
                        if (!viewModel.isTutorial1Completed) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Button(
                                    onClick = {
                                        navController.navigate("survey1")
                                              },
                                    enabled = viewModel.dayCount > 7 && !viewModel.isSurvey1Completed,
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(end = 4.dp)
                                ) {
                                    Text(text = "Survey 1")
                                }
                                Button(
                                    onClick = { navController.navigate("tutorial1") },
                                    enabled = viewModel.isSurvey1Completed,
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(start = 4.dp)
                                ) {
                                    Text(text = "Transition Tutorial 1")
                                }
                            }
                        }

                        WeekRow(
                            text = "Week 2",
                            isActive = (viewModel.dayCount > 7) && (viewModel.isTutorial1Completed),
                            checkedItems = generateWeekData(viewModel.dayCount, 1)
                        )
                        if (!viewModel.isConfirmed) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Button(
                                    onClick = { navController.navigate("survey2") },
                                    enabled = viewModel.dayCount > 14 && !viewModel.isSurvey2Completed,
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(end = 4.dp),
                                ) {
                                    Text(text = "Survey 2")
                                }
                                Button(
                                    onClick = { showDialog = true },
                                    enabled = viewModel.isSurvey2Completed,
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(start = 4.dp),
                                ) {
                                    Text(text = "Transition Tutorial 2")
                                }
                            }
                        }
                        WeekRow(
                            text = "Week 3",
                            isActive = (viewModel.dayCount > 14) && (viewModel.isConfirmed),
                            checkedItems = if (viewModel.isConfirmed) generateWeekData(
                                viewModel.dayCount,
                                2
                            ) else listOf(0, 0, 0, 0, 0, 0, 0)
                        )
                        if (!viewModel.isSurvey3Completed) {
                            Button(
                                onClick = {
                                    navController.navigate("survey3")
                                },
                                enabled = viewModel.dayCount > 21,
                                modifier = Modifier
                                    .fillMaxWidth(),
                            ) {
                                Text(text = "Survey 3")
                            }
                        }
                    }


                    if (viewModel.isConfirmed) {
                        Button(
                            onClick = { navController.navigate("review") },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(text = "Settings")
                        }
                    }

                    if (isTester) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = defaultPadding)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(defaultPadding)
                            ) {
                                Text(
                                    text = "Debug (only visible to testers)",
                                    style = MaterialTheme.typography.titleMedium,
                                )
                                Button(
                                    onClick = { navController.navigate("debug") },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(text = "Debug")
                                }
                                Button(
                                    onClick = { if (viewModel.dayCount < 22) viewModel.dayCount++ },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Day++")
                                }
                                Button(
                                    onClick = {
                                        viewModel.dayCount = 1
                                        viewModel.isSurvey1Completed = false
                                        viewModel.isSurvey2Completed = false
                                        viewModel.isSurvey3Completed = false
                                        viewModel.isTutorial1Completed = false
                                        viewModel.isConfirmed = false
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Reset Day")
                                }
                                Button(
                                    onClick = { navController.navigate("review") },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(text = "Settings")
                                }
                            }

                        }

                    }


                }

                LogoAndContact()
            }
        }
    }
}


@Composable
fun LogoAndContact() {
    val context = LocalContext.current
    val url = stringResource(id = R.string.url_privacy_policy)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .padding(vertical = 12.dp)
    ) {
        Image(
            painterResource(id = if (androidx.compose.foundation.isSystemInDarkTheme()) R.drawable.logos_wordmark_light_text else R.drawable.logos_wordmark_dark_text),
            contentDescription = null,
            modifier = Modifier
                .weight(1f) // The weight is a ratio, so both use 1f to split space equally
                .fillMaxWidth()
        )
        Column(
            horizontalAlignment = Alignment.End,
            modifier = Modifier
                .weight(1f) // The weight is a ratio, so both use 1f to split space equally
                .fillMaxWidth()
                .padding(end = 4.dp)
        ) {
            val versionName = getVersionName(context)
            Text(
                text = stringResource(id = R.string.app_name) + " " + versionName,
                style = MaterialTheme.typography.bodyMedium,
            )
            Row {
                Text("By", style = MaterialTheme.typography.bodyMedium)
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Jian Zheng",
                    style = TextStyle(textDecoration = TextDecoration.Underline),
                    modifier = Modifier
                        .clickable {
                            val emailIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "message/rfc822" // MIME type for email
                                putExtra(Intent.EXTRA_EMAIL, arrayOf("jzheng23@umd.edu"))
                                putExtra(Intent.EXTRA_SUBJECT, "From Timer")
                            }

                            if (emailIntent.resolveActivity(context.packageManager) != null) {
                                context.startActivity(
                                    Intent.createChooser(
                                        emailIntent,
                                        "Choose an email client"
                                    )
                                )
                                Log.d("email", "can do")
                            } else {
                                Log.d("email", "cannot do")
                            }
                        }
                        .padding(end = 2.dp)
                )
            }

            Text(
                text = "Privacy Policy ",
                style = TextStyle(textDecoration = TextDecoration.Underline),
                textAlign = TextAlign.End,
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
        }
    }
}

fun getVersionName(context: Context): String {
    return try {
        val packageInfo = context.packageManager.getPackageInfo(context.packageName, 0)
        packageInfo.versionName.toString()
    } catch (e: PackageManager.NameNotFoundException) {
        // Handle the exception if the package name is not found
        "Not Found"
    }
}

@Composable
fun CircleWithCheck(status: Int) {
    Box(
        modifier = Modifier
            .size(32.dp) // Circle size
            .clip(CircleShape)
            .alpha((status + 1).toFloat() / 3f)// Make the shape circular
            .background(MaterialTheme.colorScheme.primary),
        contentAlignment = Alignment.Center
    ) {
        if (status == 2) {
            Icon(
                imageVector = Icons.Default.Done,
                contentDescription = "Completed",
                tint = MaterialTheme.colorScheme.onPrimary
            )
        } else if (status == 1) {
            Icon(
                imageVector = Icons.Default.MoreVert,
                contentDescription = "Ongoing",
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.rotate(90f)
            )
        }
    }
}


@Composable
fun WeekRow(
    text: String,
    isActive: Boolean = true,
    checkedItems: List<Int>
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = defaultPadding)
            .alpha(if (isActive) 1f else 0.4f),

        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = defaultPadding)
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium,
            )
            LazyRow(
                horizontalArrangement = Arrangement.SpaceEvenly, // Space between circles
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
            ) {
                items(checkedItems.size) { index ->
                    if (isActive) {
                        CircleWithCheck(status = checkedItems[index])
                    } else {
                        CircleWithCheck(status = 0)
                    }

                }
            }
        }
    }


}

fun generateWeekData(dayCount: Int, weekOffset: Int): List<Int> {
    val daysInWeek = 7
    val currentWeekStart = weekOffset * daysInWeek + 1
//    val currentWeekEnd = currentWeekStart + daysInWeek - 1

    return List(daysInWeek) { dayIndex ->
        val dayOfWeek = currentWeekStart + dayIndex
        when {
            dayOfWeek < dayCount -> 2  // Completed
            dayOfWeek == dayCount -> 1 // Ongoing
            else -> 0 // Not started
        }
    }
}
