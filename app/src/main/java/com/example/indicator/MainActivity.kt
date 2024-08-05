package com.example.indicator

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationCompat
import androidx.core.graphics.drawable.IconCompat
import com.example.indicator.ui.theme.IndicatorTheme

class MainActivity : ComponentActivity() {

    private val screenStateReceiver = ScreenStateReceiver()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
//            val blueNotificationIcon = dynamicNotificationIcon(ic_call_answer, Color.Blue)
//            val redNotificationIcon = dynamicNotificationIcon(ic_call_answer, Color.Red)
            var numberInput by remember { mutableStateOf("") }

            IndicatorTheme {
                // A surface container using the 'background' color from the theme
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Text("Lock and then unlock, and wait a while to see the number!")
                    /*Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        TextField(
                            value = numberInput,
                            onValueChange = { numberInput = it },
                            label = { Text("Enter a number") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.padding(16.dp)
                        )

                        val number = numberInput.toIntOrNull() ?: 0
                        val notificationIcon = numberNotificationIcon(number)

                        Button(
                            onClick = {
                                showNotification(notificationIcon)
                            },
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text("Show Notification")
                        }
                    }*/
                }
            }
        }

        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_SCREEN_OFF)
        }
        registerReceiver(screenStateReceiver, filter)
        Log.d("myNotification","register receiver")
    }

//    private fun showNotification(notificationIcon: IconCompat) {
//        val notificationManager =
//            getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
//        val channelId = "default"
//        val channel =
//            NotificationChannel(
//                channelId,
//                "Default Channel",
//                NotificationManager.IMPORTANCE_DEFAULT
//            )
//        notificationManager.createNotificationChannel(channel)
//
//        val notification = NotificationCompat.Builder(this, channelId)
//            .setSmallIcon(notificationIcon)
//            .setContentTitle("Number Notification")
//            .setContentText("This is a notification with a number icon.")
//            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
//            .build()
//
//        notificationManager.notify(1, notification)
//    }
}




