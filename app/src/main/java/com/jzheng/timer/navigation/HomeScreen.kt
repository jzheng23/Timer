package com.jzheng.timer.navigation

import android.app.Application
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.google.accompanist.systemuicontroller.rememberSystemUiController
import com.jzheng.timer.isSystemInDarkTheme
import com.jzheng.timer.ui.ButtonCard
import com.jzheng.timer.ui.ComplexRadioGroup
import com.jzheng.timer.ui.InputButtonCard
import com.jzheng.timer.ui.RadioButtonGroup
import com.jzheng.timer.ui.SwitchCard
import com.jzheng.timer.ui.ThickDivider
import com.jzheng.timer.ui.TitleText
import com.jzheng.timer.ui.defaultPadding
import com.jzheng.timer.ui.theme.TimerTheme


@Composable
fun HomeScreen(
    navController: NavHostController,
) {
    TimerTheme {
        val systemUiController = rememberSystemUiController()
        val context = LocalContext.current
        val useDarkIcons = !isSystemInDarkTheme(context)
        val homeScreenViewModel = viewModel<HomeScreenViewModel>(
            factory = HomeScreenViewModelFactory(context.applicationContext as Application)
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
                        value = homeScreenViewModel.iconNumber,
                        label = "Number 0-99",
                        onValueChange = { homeScreenViewModel.updateIconInput(it) },
                        onAuthClick = {
                            homeScreenViewModel.showNotification()
                        },
                        buttonText = "Test"
                    )
                    InputButtonCard(
                        value = homeScreenViewModel.iconCornerRadius,
                        label = "0 = Square, 100 = Circle",
                        onValueChange = { homeScreenViewModel.iconCornerRadius = it },
                        onAuthClick = { homeScreenViewModel.saveIconCornerRadius() },
                        buttonText = "Set"
                    )
                    ButtonCard(
                        desc = "Clear the current notification",
                        onAuthClick = { homeScreenViewModel.clearNotification() },
                        buttonText = "Clear"
                    )
                    InputButtonCard(
                        value = homeScreenViewModel.updateInterval,
                        label = "Icon updates every X seconds",
                        onValueChange = { homeScreenViewModel.updateInterval = it },
                        onAuthClick = { homeScreenViewModel.saveUpdateInterval() },
                        buttonText = "Set"
                    )
                    SwitchCard(
                        desc = "Enable/disable the usage timer",
                        isChecked = homeScreenViewModel.isTimerEnabled,
                        onCheckedChange = { homeScreenViewModel.isTimerEnabled = it }
                    )
                    SwitchCard(
                        desc = "Enable/disable the lock timer",
                        isChecked = homeScreenViewModel.isLockTimerEnabled,
                        onCheckedChange = { homeScreenViewModel.isLockTimerEnabled = it }
                    )

                    //Color theme
                    ThickDivider()
                    TitleText("Color theme")
                    RadioButtonGroup(
                        desc = "Choose a color theme for the icon",
                        options = homeScreenViewModel.colorThemes,
                        selectedOption = homeScreenViewModel.selectedColorTheme,
                        onOptionSelected = { homeScreenViewModel.setSelectedColorTheme(it) }
                    )
                    InputButtonCard(
                        value = homeScreenViewModel.colorAtMinute,
                        label = "Icon color matures at X minutes",
                        onValueChange = { homeScreenViewModel.colorAtMinute = it },
                        onAuthClick = { homeScreenViewModel.saveColorAtMinute() },
                        buttonText = "Set"
                    )

                    //Animation
                    ThickDivider()
                    TitleText("Animation")
                    ComplexRadioGroup(
                        desc = "Choose an animation",
                        options = homeScreenViewModel.animationOptions,
                        selectedOption = homeScreenViewModel.selectedAnimation,
                        onOptionSelected = { homeScreenViewModel.setSelectedAnimation(it) },
                        onButtonClick = { option -> homeScreenViewModel.showAnimation(option) },
                        onTextFieldValueChange = { option, newValue ->
                            homeScreenViewModel.updateTextFieldValue(
                                option,
                                newValue
                            )
                        }
                    )
                    SwitchCard(
                        desc = "Enable/disable the animation",
                        isChecked = homeScreenViewModel.isAnimationEnabled,
                        onCheckedChange = { homeScreenViewModel.isAnimationEnabled = it }
                    )
                    InputButtonCard(
                        value = homeScreenViewModel.animationInterval,
                        label = "Animation at every X intervals",
                        onValueChange = { homeScreenViewModel.animationInterval = it },
                        onAuthClick = { homeScreenViewModel.saveAnimationInterval() },
                        buttonText = "Set"
                    )

                    //Message
                    ThickDivider()
                    TitleText("Message")
                    InputButtonCard(
                        value = homeScreenViewModel.messageAtMinute,
                        label = "Message shown at X minutes",
                        onValueChange = { homeScreenViewModel.messageAtMinute = it },
                        onAuthClick = { homeScreenViewModel.showToastMessage() },
                        buttonText = "Test"
                    )
                    SwitchCard(
                        desc = "Enable/disable the toast message",
                        isChecked = homeScreenViewModel.isMessageEnabled,
                        onCheckedChange = { homeScreenViewModel.isMessageEnabled = it }
                    )

                    ThickDivider()
                    Button(onClick = { navController.navigate("tutorial") }) {
                        Text("Go to Tutorial")
                    }
                }
            }
        }
    }

}