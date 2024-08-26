package com.jzheng.timer

import android.app.Application
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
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
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.accompanist.systemuicontroller.rememberSystemUiController
import com.jzheng.timer.receiver.ScreenStateReceiver
import com.jzheng.timer.tools.MyPermissionManager
import com.jzheng.timer.ui.ButtonCard
import com.jzheng.timer.ui.ComplexRadioGroup
import com.jzheng.timer.ui.InputButtonCard
import com.jzheng.timer.ui.RadioButtonGroup
import com.jzheng.timer.ui.SwitchCard
import com.jzheng.timer.ui.ThickDivider
import com.jzheng.timer.ui.TitleText
import com.jzheng.timer.ui.defaultPadding
import com.jzheng.timer.ui.theme.TimerTheme

class MainActivity : ComponentActivity() {

    private val screenStateReceiver = ScreenStateReceiver()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TimerTheme {
                val systemUiController = rememberSystemUiController()
                val useDarkIcons = !isSystemInDarkTheme(this)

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
                        val viewModel: MainViewModel = viewModel(
                            factory = ViewModelFactory(application)
                        )
                        HomeScreen(viewModel)
                    }
                }
            }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_SCREEN_OFF)
        }
        registerReceiver(screenStateReceiver, filter)
    }
}

class ViewModelFactory(private val application: Application) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MainViewModel(application) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

@Composable
fun HomeScreen(
    viewModel: MainViewModel
) {
    val context = LocalContext.current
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
            value = viewModel.iconNumber,
            label = "Number 0-99",
            onValueChange = { viewModel.updateIconInput(it) },
            onAuthClick = {
                if (MyPermissionManager.checkNotificationPermission(context)) {
                    viewModel.showNotification()
                } else {
                    MyPermissionManager.grantNotificationPermission(context)
                }
            },
            buttonText = "Test"
        )
        InputButtonCard(
            value = viewModel.iconCornerRadius,
            label = "0 = Square, 100 = Circle",
            onValueChange = { viewModel.iconCornerRadius = it },
            onAuthClick = { viewModel.saveIconCornerRadius() },
            buttonText = "Set"
        )
        ButtonCard(
            desc = "Clear the current notification",
            onAuthClick = { viewModel.clearNotification() },
            buttonText = "Clear"
        )
        InputButtonCard(
            value = viewModel.updateInterval,
            label = "Icon updates every X seconds",
            onValueChange = { viewModel.updateInterval = it },
            onAuthClick = { viewModel.saveUpdateInterval() },
            buttonText = "Set"
        )
        SwitchCard(
            desc = "Enable/disable the usage timer",
            isChecked = viewModel.isTimerEnabled,
            onCheckedChange = { viewModel.isTimerEnabled = it }
        )
        SwitchCard(
            desc = "Enable/disable the lock timer",
            isChecked = viewModel.isLockTimerEnabled,
            onCheckedChange = { viewModel.isLockTimerEnabled = it }
        )

        //Color theme
        ThickDivider()
        TitleText("Color theme")
        RadioButtonGroup(
            desc = "Choose a color theme for the icon",
            options = viewModel.colorThemes,
            selectedOption = viewModel.selectedColorTheme,
            onOptionSelected = { viewModel.setSelectedColorTheme(it) }
        )
        InputButtonCard(
            value = viewModel.colorAtMinute,
            label = "Icon color matures at X minutes",
            onValueChange = { viewModel.colorAtMinute = it },
            onAuthClick = { viewModel.saveColorAtMinute() },
            buttonText = "Set"
        )

        //Animation
        ThickDivider()
        TitleText("Animation")
        ComplexRadioGroup(
            desc = "Choose an animation",
            options = viewModel.animationOptions,
            selectedOption = viewModel.selectedAnimation,
            onOptionSelected = { viewModel.setSelectedAnimation(it) },
            onButtonClick = { option -> viewModel.showAnimation(option) },
            onTextFieldValueChange = { option, newValue ->
                viewModel.updateTextFieldValue(
                    option,
                    newValue
                )
            }
        )
        SwitchCard(
            desc = "Enable/disable the animation",
            isChecked = viewModel.isAnimationEnabled,
            onCheckedChange = { viewModel.isAnimationEnabled = it }
        )
        InputButtonCard(
            value = viewModel.animationInterval,
            label = "Animation at every X intervals",
            onValueChange = { viewModel.animationInterval = it },
            onAuthClick = { viewModel.saveAnimationInterval() },
            buttonText = "Set"
        )

        //Message
        ThickDivider()
        TitleText("Message")
        InputButtonCard(
            value = viewModel.messageAtMinute,
            label = "Message shown at X minutes",
            onValueChange = { viewModel.messageAtMinute = it },
            onAuthClick = { viewModel.showToastMessage() },
            buttonText = "Test"
        )
        SwitchCard(
            desc = "Enable/disable the toast message",
            isChecked = viewModel.isMessageEnabled,
            onCheckedChange = { viewModel.isMessageEnabled = it }
        )
    }
}







