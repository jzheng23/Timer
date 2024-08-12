package com.jzheng.timer

import android.app.Application
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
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
import com.jzheng.timer.receiver.ScreenStateReceiver
import com.jzheng.timer.tools.MyPermissionManager
import com.jzheng.timer.ui.ButtonCard
import com.jzheng.timer.ui.ComplexRadioGroup
import com.jzheng.timer.ui.InputButtonCard
import com.jzheng.timer.ui.RadioButtonGroup
import com.jzheng.timer.ui.SwitchCard
import com.jzheng.timer.ui.TitleText
import com.jzheng.timer.ui.defaultPadding
import com.jzheng.timer.ui.theme.TimerTheme
import com.google.accompanist.systemuicontroller.rememberSystemUiController

class MainActivity : ComponentActivity() {

    private val screenStateReceiver = ScreenStateReceiver()

    @OptIn(ExperimentalMaterial3Api::class)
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
                Scaffold(
                    topBar = {
                    },
                    content = {
                        Surface(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(it),
                        ) {
                            val context = LocalContext.current
                            val viewModel: MainViewModel = viewModel(
                                factory = ViewModelFactory(context.applicationContext as Application)
                            )
                            HomeScreen(viewModel)
                        }
                    }
                )

            }

            val filter = IntentFilter().apply {
                addAction(Intent.ACTION_SCREEN_ON)
                addAction(Intent.ACTION_SCREEN_OFF)
            }
            registerReceiver(screenStateReceiver, filter)
            Log.d("myNotification", "register receiver")
        }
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
        TitleText("Icon")
        InputButtonCard(
            value = viewModel.iconNumberInput,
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
        ButtonCard(
            desc = "Clear the current notification",
            onAuthClick = { viewModel.clearNotification() },
            buttonText = "Clear"
        )
        InputButtonCard(
            value = viewModel.updateIntervalInput,
            label = "updates every 60 seconds",
            onValueChange = { viewModel.updateIntervalInput = it },
            onAuthClick = { viewModel.saveUpdateIntervalInput() },
            buttonText = "Set"
        )
        HorizontalDivider(
            color = MaterialTheme.colorScheme.outline
        )
        TitleText("Message")
        InputButtonCard(
            value = viewModel.minuteNumberInput,
            label = "Message at X minutes",
            onValueChange = { viewModel.updateMinuteInput(it) },
            onAuthClick = { viewModel.showToastMessage() },
            buttonText = "Test"
        )
        SwitchCard(
            desc = "Enable/disable the toast message",
            isChecked = viewModel.isMessageEnabled,
            onCheckedChange = { viewModel.setMessageStatus(it) }
        )


        HorizontalDivider(
            color = MaterialTheme.colorScheme.outline
        )
        TitleText("Color theme")
        RadioButtonGroup(
            desc = "Choose a color theme for the icon",
            options = viewModel.colorThemes,
            selectedOption = viewModel.selectedColorTheme,
            onOptionSelected = { viewModel.setSelectedColorTheme(it) }
        )

        HorizontalDivider(
            color = MaterialTheme.colorScheme.outline
        )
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
            onCheckedChange = { viewModel.setAnimationStatus(it) }
        )

    }

}







