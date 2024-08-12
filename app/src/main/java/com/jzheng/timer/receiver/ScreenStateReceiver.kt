package com.jzheng.timer.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.jzheng.timer.service.LockTimerService
import com.jzheng.timer.service.TimerService


class ScreenStateReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        when (intent?.action) {
            Intent.ACTION_SCREEN_ON -> {
                // Screen unlocked
                context?.stopService(Intent(context, LockTimerService::class.java))
                context?.startService(Intent(context, TimerService::class.java))
            }

            Intent.ACTION_SCREEN_OFF -> {
                //Screen locked
//                context?.stopService(Intent(context, TimerService::class.java))
//                if (context != null) {
//                    NotificationHelper(context).clearNotification()
//                }
                context?.stopService(Intent(context, TimerService::class.java))
                context?.startService(Intent(context, LockTimerService::class.java))
            }
        }
    }
}
