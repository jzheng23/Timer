package com.jzheng.timer.ui.navigation

import android.app.Application
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.google.accompanist.systemuicontroller.rememberSystemUiController
import com.jzheng.timer.data.Constants.defaultPadding
import com.jzheng.timer.tools.isSystemInDarkTheme
import com.jzheng.timer.ui.ButtonCard
import com.jzheng.timer.ui.ComplexRadioGroup
import com.jzheng.timer.ui.InputButtonCard
import com.jzheng.timer.ui.RadioButtonGroup
import com.jzheng.timer.ui.SwitchCard
import com.jzheng.timer.ui.ThickDivider
import com.jzheng.timer.ui.TitleText
import com.jzheng.timer.ui.theme.TimerTheme

@Composable
fun TesterScreen(
//    navController: NavHostController
) {
    TimerTheme {
        val systemUiController = rememberSystemUiController()
        val context = LocalContext.current
        val useDarkIcons = !isSystemInDarkTheme(context)
        val debugScreenViewModel = viewModel<DebugScreenViewModel>(
            factory = DebugScreenViewModelFactory(context.applicationContext as Application)
        )
        SideEffect {
            systemUiController.setSystemBarsColor(
                color = if (useDarkIcons) Color.White else Color.Black,
                darkIcons = useDarkIcons
            )
        }
        Scaffold { paddingValues ->
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
            ) {
                Column(
                    verticalArrangement = Arrangement.Top,
                    horizontalAlignment = Alignment.Start,
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .fillMaxSize()
                        .padding(defaultPadding * 2)
                ) {
                    //Icon
                    TitleText("Icon")
                    InputButtonCard(
                        value = debugScreenViewModel.iconNumber,
                        label = "Number 0-99",
                        onValueChange = { debugScreenViewModel.updateIconInput(it) },
                        onAuthClick = {
                            debugScreenViewModel.showNotification()
                        },
                        buttonText = "Test"
                    )
                    InputButtonCard(
                        value = debugScreenViewModel.iconCornerRadius,
                        label = "0 = Square, 100 = Circle",
                        onValueChange = { debugScreenViewModel.iconCornerRadius = it },
                        onAuthClick = { debugScreenViewModel.saveIconCornerRadius() },
                        buttonText = "Set"
                    )
                    ButtonCard(
                        desc = "Clear the current notification",
                        onAuthClick = { debugScreenViewModel.clearNotification() },
                        buttonText = "Clear"
                    )
                    InputButtonCard(
                        value = debugScreenViewModel.updateInterval,
                        label = "Icon updates every X seconds",
                        onValueChange = { debugScreenViewModel.updateInterval = it },
                        onAuthClick = { debugScreenViewModel.saveUpdateInterval() },
                        buttonText = "Set"
                    )
                    SwitchCard(
                        desc = "Enable/disable the usage timer",
                        isChecked = debugScreenViewModel.isTimerEnabled,
                        onCheckedChange = { debugScreenViewModel.isTimerEnabled = it }
                    )
                    SwitchCard(
                        desc = "Enable/disable the lock timer",
                        isChecked = debugScreenViewModel.isLockTimerEnabled,
                        onCheckedChange = { debugScreenViewModel.isLockTimerEnabled = it }
                    )

                    //Color theme
                    ThickDivider()
                    TitleText("Color theme")
                    RadioButtonGroup(
                        desc = "Choose a color theme for the icon",
                        options = debugScreenViewModel.colorThemes,
                        selectedOption = debugScreenViewModel.selectedColorTheme,
                        onOptionSelected = { debugScreenViewModel.setSelectedColorTheme(it) }
                    )
                    InputButtonCard(
                        value = debugScreenViewModel.colorAtMinute,
                        label = "Icon color matures at X minutes",
                        onValueChange = { debugScreenViewModel.colorAtMinute = it },
                        onAuthClick = { debugScreenViewModel.saveColorAtMinute() },
                        buttonText = "Set"
                    )

                    //Animation
                    ThickDivider()
                    TitleText("Animation")
                    ComplexRadioGroup(
                        desc = "Choose an animation",
                        options = debugScreenViewModel.animationOptions,
                        selectedOption = debugScreenViewModel.selectedAnimation,
                        onOptionSelected = { debugScreenViewModel.setSelectedAnimation(it) },
                        onButtonClick = { option -> debugScreenViewModel.showAnimation(option) },
                        onTextFieldValueChange = { option, newValue ->
                            debugScreenViewModel.updateTextFieldValue(
                                option,
                                newValue
                            )
                        }
                    )
                    SwitchCard(
                        desc = "Enable/disable the animation",
                        isChecked = debugScreenViewModel.isAnimationEnabled,
                        onCheckedChange = { debugScreenViewModel.isAnimationEnabled = it }
                    )
                    InputButtonCard(
                        value = debugScreenViewModel.animationInterval,
                        label = "Animation at every X intervals",
                        onValueChange = { debugScreenViewModel.animationInterval = it },
                        onAuthClick = { debugScreenViewModel.saveAnimationInterval() },
                        buttonText = "Set"
                    )

                    //Message
                    ThickDivider()
                    TitleText("Message")
                    InputButtonCard(
                        value = debugScreenViewModel.messageAtMinute,
                        label = "Message shown at X minutes",
                        onValueChange = { debugScreenViewModel.messageAtMinute = it },
                        onAuthClick = { debugScreenViewModel.showToastMessage() },
                        buttonText = "Test"
                    )
                    SwitchCard(
                        desc = "Enable/disable the toast message",
                        isChecked = debugScreenViewModel.isMessageEnabled,
                        onCheckedChange = { debugScreenViewModel.isMessageEnabled = it }
                    )
                }
            }
        }
    }
}