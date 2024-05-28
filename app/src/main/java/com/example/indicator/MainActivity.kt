package com.example.indicator

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.core.R.drawable.ic_call_answer
import androidx.core.app.NotificationCompat
import androidx.core.graphics.drawable.IconCompat
import com.example.indicator.ui.theme.IndicatorTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val blueNotificationIcon = DynamicNotificationIcon(ic_call_answer, Color.Blue)
            val redNotificationIcon = DynamicNotificationIcon(ic_call_answer, Color.Red)


            IndicatorTheme {
                // A surface container using the 'background' color from the theme
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Button(
                            onClick = {
                                showNotification(blueNotificationIcon)
                            }
                        ) {
                            Text("Show Blue Notification")
                        }
                        Button(
                            onClick = {
                                showNotification(redNotificationIcon)
                            }
                        ) {
                            Text("Show Red Notification")
                        }
                    }
                }
            }
        }
    }


    private fun showNotification(notificationIcon: IconCompat) {
        val notificationManager =
            getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "default"
        val channel = NotificationChannel(
            channelId,
            "Default Channel",
            NotificationManager.IMPORTANCE_DEFAULT
        )
        notificationManager.createNotificationChannel(channel)

        val notification = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(notificationIcon)
            .setContentTitle("Dynamic Notification")
            .setContentText("This is a notification with a dynamic icon color.")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        notificationManager.notify(1, notification)
    }
}
