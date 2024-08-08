package com.example.indicator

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
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.indicator.ui.ButtonCard
import com.example.indicator.ui.InputButtonCard
import com.example.indicator.ui.RadioButtonGroup
import com.example.indicator.ui.RadioButtonGroupWithButtons
import com.example.indicator.ui.SwitchCard
import com.example.indicator.ui.TitleText
import com.example.indicator.ui.defaultPadding
import com.example.indicator.ui.theme.IndicatorTheme

class MainActivity : ComponentActivity() {

    private val screenStateReceiver = ScreenStateReceiver()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            IndicatorTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val context = LocalContext.current
                    val viewModel: MainViewModel = viewModel(
                        factory = ViewModelFactory(context.applicationContext as Application)
                    )
                    HomeScreen(viewModel)
                }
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
    Column(
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.Start,
        modifier = Modifier
            .wrapContentHeight()
            .padding(defaultPadding * 2)
    ) {
        TitleText("Icon")
        InputButtonCard(
            value = viewModel.iconNumberInput,
            label = "Number 0-99",
            onValueChange = { viewModel.updateIconInput(it) },
            onAuthClick = { viewModel.showNotification() },
            buttonText = "Test"
        )
        ButtonCard(
            desc = "Clear the current notification",
            onAuthClick = { viewModel.clearNotification() },
            buttonText = "Clear"
        )
        HorizontalDivider(
            color = MaterialTheme.colorScheme.outline
        )
        TitleText("Message")
        InputButtonCard(
            value = viewModel.minuteNumberInput,
            label = "Message at X minutes",
            onValueChange = { viewModel.updateMinuteInput(it)} ,
            onAuthClick = { viewModel.showToastMessage() },
            buttonText = "Test"
        )
        SwitchCard(
            desc = "Enable/disable the toast message",
            isChecked = viewModel.isMessageChecked,
            onCheckedChange = { viewModel.isMessageChecked = it }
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
        RadioButtonGroupWithButtons(
            desc = "Choose an animation",
            options = viewModel.animationOptions,
            selectedOption = viewModel.selectedAnimation,
            onOptionSelected = { viewModel.setSelectedAnimation(it) },
        )


//        ButtonCard(
//            desc = "Test the circling animation",
//            onAuthClick = { viewModel.showCirclingAnimation() },
//            buttonText = "Test"
//        )
//        ButtonCard(
//            desc = "Test the blinking animation",
//            onAuthClick = { viewModel.showBlinkingAnimation() },
//            buttonText = "Test"
//        )
        SwitchCard(
            desc = "Enable/disable the animation",
            isChecked = viewModel.isAnimationChecked,
            onCheckedChange = { viewModel.isAnimationChecked = it }
        )

    }

}







