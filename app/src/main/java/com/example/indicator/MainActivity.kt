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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.indicator.ui.InputButtonCard
import com.example.indicator.ui.RadioButtonGroup
import com.example.indicator.ui.SwitchCard
import com.example.indicator.ui.mediumPadding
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
//                    Text("Lock and then unlock, and wait a while to see the number!")
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .padding(mediumPadding),
    ){
        Column(
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .wrapContentHeight()
                .padding(mediumPadding),
        ) {
            InputButtonCard(
                title = "Test the icon",
                value = viewModel.numberInput,
                onValueChange = { viewModel.updateNumberInput(it) },
                onAuthClick = { viewModel.showNotification() },
                buttonText = "Test"
            )

            Button(
                onClick = {
                    viewModel.clearNotification()
                },
                modifier = Modifier.padding(16.dp)
            ) {
                Text("Clear Notification")
            }
            HorizontalDivider(
                color = MaterialTheme.colorScheme.outline
            )
            InputButtonCard(
                title = "Message settings",
                value = "",
                buttonText = "Set"
            )
            HorizontalDivider(
                color = MaterialTheme.colorScheme.outline
            )
            val options = listOf("Option 1", "Option 2", "Option 3")
            var selectedOption by remember { mutableStateOf(options[0]) }
            RadioButtonGroup(
                options = options,
                selectedOption = selectedOption,
                onOptionSelected =  { selectedOption = it}
            )
        }
    }

}





