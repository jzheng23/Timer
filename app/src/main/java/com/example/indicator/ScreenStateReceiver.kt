package com.example.indicator

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent


class ScreenStateReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        when (intent?.action) {
            Intent.ACTION_SCREEN_ON -> {
                // Screen unlocked
                context?.stopService(Intent(context, TimerService::class.java))
                context?.startService(Intent(context, TimerService::class.java))
            }

            Intent.ACTION_SCREEN_OFF -> {
                //Screen locked
//                context?.stopService(Intent(context, TimerService::class.java))
//                if (context != null) {
//                    NotificationHelper(context).clearNotification()
//                }
                context?.startService(Intent(context, TimerService::class.java))
            }
        }
    }
}
