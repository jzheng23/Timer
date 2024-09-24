package com.jzheng.timer.navigation

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PathMeasure
import android.graphics.RectF
import android.graphics.Typeface
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.jzheng.timer.R
import com.jzheng.timer.ui.ButtonCard
import com.jzheng.timer.ui.InputCard
import com.jzheng.timer.ui.RadioButtonGroup
import com.jzheng.timer.ui.SwitchCard
import com.jzheng.timer.ui.defaultPadding
import com.jzheng.timer.ui.theme.TimerTheme

@Composable
fun TutorialPageTemplate(
    title: String,
    description: String,
    isNextEnabled: Boolean,
    onPreviousClick: () -> Unit,
    onNextClick: () -> Unit,
    navController: NavController,
    sharedViewModel: SharedViewModel,
    content: @Composable () -> Unit,
) {
    TimerTheme {
        Surface(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.background)
                .fillMaxSize(),
        ) {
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
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineSmall,
                        modifier = Modifier.padding(bottom = defaultPadding * 2),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodyLarge
                    )
                    content()
                }

                if (!sharedViewModel.isAllTested) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Button(
                            onClick = onPreviousClick,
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
                        onClick = { navController.navigate("review") },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Back to review")
                    }
                }
            }
        }
    }
}


@Composable
fun IntroPage(
    navController: NavController
) {
    TutorialPageTemplate(
        title = "Threshold-based signals",
        description = stringResource(R.string.intro_features),
        isNextEnabled = true,
        onPreviousClick = { navController.navigate("home") },
        onNextClick = { navController.navigate("threshold") },
        navController = navController,
        sharedViewModel = viewModel(),
        content = {
            Image(
                bitmap = createIcon().asImageBitmap(),
                contentDescription = "Art icon",
                modifier = Modifier.size(24.dp),
                colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(MaterialTheme.colorScheme.onBackground)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.intro_features_2),
                style = MaterialTheme.typography.bodyLarge,
            )
        },
    )
}

fun createIcon(): Bitmap {
    val size = 192
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)

    val backgroundColor = Color.Transparent
    val textColor = Color.White

    val backgroundPaint = Paint().apply {
        isAntiAlias = true
        color = backgroundColor.toArgb()
        style = Paint.Style.FILL
    }

    val framePaint = Paint().apply {
        isAntiAlias = true
        color = textColor.toArgb()
        style = Paint.Style.STROKE // Set to STROKE to draw only the outline
        strokeWidth = size * 0.05f // Adjust the thickness of the circle
    }

    val radius = size * 0.45f
    val circleX = size / 2f
    val circleY = size / 2f

    canvas.drawCircle(circleX, circleY, radius, backgroundPaint)


    val path = Path()
    val rect = RectF(size * 0.05f, size * 0.05f, size * 0.95f, size * 0.95f)
    val cornerRadius = size * 0.3f
//        path.addRoundRect(rect, cornerRadius, cornerRadius, Path.Direction.CW)

    path.moveTo(rect.centerX(), rect.top)
// Add the right half of the top edge and the right-top corner
    path.arcTo(
        RectF(
            rect.right - cornerRadius * 2,
            rect.top,
            rect.right,
            rect.top + cornerRadius * 2
        ), 270f, 90f
    )
// Add the right edge and bottom-right corner
    path.arcTo(
        RectF(
            rect.right - cornerRadius * 2,
            rect.bottom - cornerRadius * 2,
            rect.right,
            rect.bottom
        ), 0f, 90f
    )
// Add the bottom edge and bottom-left corner
    path.arcTo(
        RectF(
            rect.left,
            rect.bottom - cornerRadius * 2,
            rect.left + cornerRadius * 2,
            rect.bottom
        ), 90f, 90f
    )
// Add the left edge and top-left corner
    path.arcTo(
        RectF(
            rect.left,
            rect.top,
            rect.left + cornerRadius * 2,
            rect.top + cornerRadius * 2
        ), 180f, 90f
    )
// Close the path by adding the left half of the top edge
    path.lineTo(rect.centerX(), rect.top)

    val pathMeasure = PathMeasure(path, false)
    val pathLength = pathMeasure.length

    val partialPath = Path()
    pathMeasure.getSegment(0f, pathLength, partialPath, true)

    canvas.drawPath(partialPath, framePaint)

    val textPaint = Paint().apply {
        isAntiAlias = true
        color = textColor.toArgb()
        textSize = size * 0.65f
        textAlign = Paint.Align.CENTER
        typeface =
            Typeface.create(Typeface.DEFAULT_BOLD, Typeface.BOLD) // Make the text bold
    }
    val textX = size / 2f
    val textY = (size / 2f) - ((textPaint.descent() + textPaint.ascent()) / 2f)

    canvas.drawText(99.toString(), textX, textY, textPaint)

    return bitmap
}

@Composable
fun ThresholdPage(
    viewModel: SharedViewModel,
    navController: NavController
) {
    TutorialPageTemplate(
        title = "Threshold of session length",
        description = stringResource(R.string.threshold),
        isNextEnabled = true,
        onPreviousClick = { navController.navigate("intro") },
        onNextClick = { navController.navigate("threshold_2") },
        navController = navController,
        sharedViewModel = viewModel,
        content = {
            TableContent()
            Text(
                text = stringResource(R.string.table_desc),
                style = MaterialTheme.typography.bodyLarge,
            )
            Spacer(modifier = Modifier.height(10.dp))
        }
    )
}


@Composable
fun ThresholdPage2(
    viewModel: SharedViewModel,
    navController: NavController
) {
    TutorialPageTemplate(
        title = "Threshold of session length",
        description = stringResource(R.string.threshold),
        isNextEnabled = true,
        onPreviousClick = { navController.navigate("threshold") },
        onNextClick = { navController.navigate("threshold_3") },
        navController = navController,
        sharedViewModel = viewModel,
        content = {
            TableContent(highlightRow = 5)
            Text(
                text = stringResource(R.string.table_desc_2),
                style = MaterialTheme.typography.bodyLarge,
            )
            Spacer(modifier = Modifier.height(10.dp))
        }
    )
}


@Composable
fun ThresholdPage3(
    viewModel: SharedViewModel,
    navController: NavController
) {
    TutorialPageTemplate(
        title = "Threshold of session length",
        description = stringResource(R.string.threshold),
        isNextEnabled = true,
        onPreviousClick = { navController.navigate("threshold_2") },
        onNextClick = { navController.navigate("threshold_4") },
        navController = navController,
        sharedViewModel = viewModel,
        content = {
            TableContent(highlightRow = 3)
            Text(
                text = stringResource(R.string.table_desc_3),
                style = MaterialTheme.typography.bodyLarge,
            )
            Spacer(modifier = Modifier.height(10.dp))
        }
    )
}


@Composable
fun ThresholdPage4(
    viewModel: SharedViewModel,
    navController: NavController
) {
    TutorialPageTemplate(
        title = "Threshold of session length",
        description = stringResource(R.string.threshold),
        isNextEnabled = true,
        onPreviousClick = { navController.navigate("threshold_3") },
        onNextClick = { navController.navigate("content") },
        navController = navController,
        sharedViewModel = viewModel,
        content = {
            TableContent()
            Text(
                text = stringResource(R.string.table_desc_4),
                style = MaterialTheme.typography.bodyLarge,
            )
            Spacer(modifier = Modifier.height(10.dp))
            InputCard(
                desc = "Set your threshold",
                value = viewModel.thresholdInMinute,
                label = "The threshold (in minutes)",
                onValueChange = {
                    viewModel.thresholdInMinute = it
                    viewModel.saveThresholdInMinute()
                },
            )
            Spacer(modifier = Modifier.height(10.dp))
        }
    )
}

@Composable
fun ContentScreen(
    viewModel: SharedViewModel,
    navController: NavController
) {
    TutorialPageTemplate(
        title = "Attention signals",
        description = "You have set the threshold to ${viewModel.thresholdInMinute} minutes. When the session duration surpasses ${viewModel.thresholdInMinute} minutes, you will see the following signals.",
        isNextEnabled = true,
        onPreviousClick = { navController.navigate("threshold_4") },
        onNextClick = { navController.navigate("color_change") },
        navController = navController,
        sharedViewModel = viewModel(),
        content = {
            Column(
                modifier = Modifier
                    .fillMaxSize(),
                horizontalAlignment = Alignment.Start
            ) {
                Spacer(modifier = Modifier.height(4.dp))
                ArtIconWithText(
                    painter = painterResource(id = R.drawable.art),
                    text = "Color change"
                )
                ArtIconWithText(
                    painter = painterResource(id = R.drawable.chat),
                    text = "Toast message"
                )
                ArtIconWithText(
                    painter = painterResource(id = R.drawable.animate),
                    text = "Animation"
                )
                ArtIconWithText(
                    painter = painterResource(id = R.drawable.volume),
                    text = "Sound"
                )
                ArtIconWithText(
                    painter = painterResource(id = R.drawable.vibrate),
                    text = "Vibration"
                )
            }

        },
    )
}

@Composable
fun ColorChangePage(
    viewModel: SharedViewModel,
    navController: NavController
) {
    TutorialPageTemplate(
        title = "Color change",
        description = stringResource(R.string.color_change),
        isNextEnabled = viewModel.isColorTested,
        onPreviousClick = { navController.navigate("content") },
        onNextClick = { navController.navigate("message") },
        sharedViewModel = viewModel,
        navController = navController
    ) {
        ButtonCard(
            desc = "Change the icon color",
            onAuthClick = {
                viewModel.testColor()
                viewModel.isColorTested = true
            },
            buttonText = "Test"
        )
        SwitchCard(
            desc = "Enable/disable the color change",
            isChecked = viewModel.isColorEnabled,
            onCheckedChange = {
                if (it) {
                    viewModel.saveColorTheme(1)
                } else {
                    viewModel.saveColorTheme(0)
                }
                viewModel.isColorEnabled = it
            }
        )
        SwitchCard(
            desc = "Use yellow instead of red (for color-blind)",
            isChecked = viewModel.isYellowEnabled,
            onCheckedChange = {
                if (it) {
                    viewModel.saveColorTheme(2)
                } else {
                    viewModel.saveColorTheme(1)
                }
                viewModel.isYellowEnabled = it
            },
            isEnabled = viewModel.isColorEnabled
        )
    }
}

@Composable
fun MessagePage(
    viewModel: SharedViewModel,
    navController: NavController
) {
    TutorialPageTemplate(
        title = "Toast message",
        description = stringResource(R.string.toast_message_test),
        isNextEnabled = viewModel.isMessageTested,

        onPreviousClick = { navController.navigate("color_change") },
        onNextClick = { navController.navigate("animation") },
        sharedViewModel = viewModel,
        navController = navController
    ) {
        ButtonCard(
            desc = "Show a toast message",
            onAuthClick = {
                viewModel.testMessage()
                viewModel.isMessageTested = true
            },
            buttonText = "Test"
        )
        RadioButtonGroup(
            desc = "When to show the toast message?",
            options = viewModel.options,
            selectedOption = viewModel.messageFrequency,
            onOptionSelected = {
                viewModel.saveMessageFrequency(it)
            }
        )
    }
}

@Composable
fun AnimationPage(
    viewModel: SharedViewModel,
    navController: NavController
) {
    TutorialPageTemplate(
        title = "Animation",
        description = stringResource(R.string.animation),
        isNextEnabled = viewModel.isAnimationTested,

        onPreviousClick = { navController.navigate("message") },
        onNextClick = { navController.navigate("sound") },
        sharedViewModel = viewModel,
        navController = navController,
    ) {
        ButtonCard(
            desc = "Play an animation",
            onAuthClick = {
                viewModel.testAnimation()
                viewModel.isAnimationTested = true
            },
            buttonText = "Test"
        )
        RadioButtonGroup(
            desc = "When to show the animation?",
            options = viewModel.options,
            selectedOption = viewModel.animationFrequency,
            onOptionSelected = {
                viewModel.saveAnimationFrequency(it)
            }
        )
        RadioButtonGroup(
            desc = "Which animation to show?",
            options = listOf("Blinking", "Circling"),
            selectedOption = viewModel.selectedAnimation,
            isEnabled = (viewModel.animationFrequency != "Never/disabled"),
            onOptionSelected = {
                viewModel.saveSelectedAnimation(it)
            }
        )
    }
}

@Composable
fun SoundPage(
    viewModel: SharedViewModel,
    navController: NavController
) {
    TutorialPageTemplate(
        title = "Sound",
        description = stringResource(R.string.play_sound),
        isNextEnabled = viewModel.isSoundTested,
        onPreviousClick = { navController.navigate("animation") },
        onNextClick = { navController.navigate("vibration") },
        sharedViewModel = viewModel,
        navController = navController
    ) {
        var showDialog by remember { mutableStateOf(false) }

        val context = LocalContext.current
        ButtonCard(
            desc = "Play a sound",
            onAuthClick = {
                if (viewModel.checkRingerMode() == 2) {
                    viewModel.testSound()
                    viewModel.isSoundTested = true
                } else {
                    showDialog = true
                }
            },
            buttonText = "Test"
        )
        if (showDialog) {
            AlertDialog(
                onDismissRequest = { showDialog = false },
                title = {
                    Text("Phone is muted")
                },
                text = {
                    Text("${viewModel.checkSoundProfile()}. " + stringResource(R.string.sound_permission))
                },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.openVideo()
                            showDialog = false
                        }
                    ) {
                        Text("Confirm")
                    }
                },
                dismissButton = {
                    Button(onClick = { openMode(context) }) {
                        Text("Show me how")

                    }
                }
            )
        }
        RadioButtonGroup(
            desc = "When to play the sound?",
            options = viewModel.options,
            selectedOption = if (viewModel.checkRingerMode() == 2) {
                viewModel.soundFrequency
            } else viewModel.options[2],
            isEnabled = (viewModel.checkRingerMode() == 2),
            onOptionSelected = {
                viewModel.saveSoundFrequency(it)
            }
        )
    }
}


fun openMode(
    context: Context
) {
    val url = context.getString(R.string.url_ringer_mode)
    try {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        context.startActivity(intent)
    } catch (e: Exception) {
        // Handle the exception when no Activity can handle the Intent
    }
}

@Composable
fun VibrationPage(
    viewModel: SharedViewModel,
    navController: NavController
) {
    TutorialPageTemplate(
        title = "Vibration",
        description = stringResource(R.string.play_vib),
        isNextEnabled = viewModel.isVibrationTested,
        onPreviousClick = { navController.navigate("sound") },
        onNextClick = { navController.navigate("review") },
        sharedViewModel = viewModel,
        navController = navController
    ) {
        val context = LocalContext.current
        var showDialog by remember { mutableStateOf(false) }
        ButtonCard(
            desc = "Play a vibration",
            onAuthClick = {
                if (viewModel.checkRingerMode() != 0) {
                    viewModel.testVibration()
                    viewModel.isVibrationTested = true
                } else {
                    showDialog = true
                }
            },
            buttonText = "Test"
        )
        if (showDialog) {
            AlertDialog(
                onDismissRequest = { showDialog = false },
                title = {
                    Text("Vibration is disabled")
                },
                text = {
                    Text("${viewModel.checkSoundProfile()}. " + stringResource(R.string.vibration_permission))
                },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.openVideo()
                            showDialog = false
                        }
                    ) {
                        Text("Confirm")
                    }
                },
                dismissButton = {
                    Button(onClick = { openMode(context) }) {
                        Text("Show me how")

                    }
                }
            )
        }
        RadioButtonGroup(
            desc = "When to play the vibration?",
            options = viewModel.options,
            selectedOption = if (viewModel.checkRingerMode() != 0) {
                viewModel.vibrationFrequency
            } else viewModel.options[2],
            isEnabled = (viewModel.checkRingerMode() != 0),
            onOptionSelected = {
                viewModel.saveVibrationFrequency(it)
            }
        )
    }
}


@Composable
fun TableContent(
    highlightRow: Int? = null
) {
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
        tableData.forEachIndexed { index, (duration, percentage) ->
            TableRow(
                header = false,
                duration = duration,
                percentage = percentage,
                isHighlighted = index == highlightRow
            )
        }
    }
}

@Composable
fun TableRow(
    header: Boolean,
    duration: String,
    percentage: String,
    isHighlighted: Boolean = false
) {
    val borderColor = MaterialTheme.colorScheme.outline
    val backgroundColor = if (isHighlighted) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.surface
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .border(BorderStroke(1.dp, borderColor))
            .background(backgroundColor),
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
                color = if (isHighlighted) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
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
                color = if (isHighlighted) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .padding(horizontal = 8.dp)
                    .align(Alignment.CenterEnd)
            )
        }
    }
}


@Composable
fun ArtIconWithText(
    painter: Painter,
    text: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(8.dp)
    ) {
        Image(
            painter = painter,
            contentDescription = "Art icon",
            modifier = Modifier.size(24.dp),
            colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(MaterialTheme.colorScheme.onBackground)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = text)
    }
}