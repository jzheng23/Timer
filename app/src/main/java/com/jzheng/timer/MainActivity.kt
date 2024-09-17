package com.jzheng.timer

import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.jzheng.timer.navigation.Navigation
import com.jzheng.timer.receiver.ScreenStateReceiver
import com.jzheng.timer.ui.theme.TimerTheme

class MainActivity : ComponentActivity() {

    private val screenStateReceiver = ScreenStateReceiver()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TimerTheme {
                Navigation()
            }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_SCREEN_OFF)
        }
        registerReceiver(screenStateReceiver, filter)
    }
}










