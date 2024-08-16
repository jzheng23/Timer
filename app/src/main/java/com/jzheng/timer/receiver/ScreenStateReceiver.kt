package com.jzheng.timer.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.jzheng.timer.R
import com.jzheng.timer.service.TimerService
import com.jzheng.timer.tools.MyPreferenceManager


class ScreenStateReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        if (context == null || intent == null) return
        val serviceIntent = Intent(context, TimerService::class.java)

        when (intent.action) {
            Intent.ACTION_SCREEN_ON -> {
//                context.stopService(Intent(context, LockTimerService::class.java))
//                if (MyPreferenceManager.getBoolean(
//                        context,
//                        context.getString(R.string.is_timer_enabled)
//                    )
//                ) {
//                    context.startService(Intent(context, TimerService::class.java))
//                }
                serviceIntent.apply { putExtra("isScreenOn",true) }

            }

            Intent.ACTION_SCREEN_OFF -> {
//                context.stopService(Intent(context, TimerService::class.java))
//                if (MyPreferenceManager.getBoolean(
//                        context,
//                        context.getString(R.string.is_lock_timer_enabled)
//                    )
//                ) {
//                    context.startService(Intent(context, LockTimerService::class.java))
//                }
                serviceIntent.apply { putExtra("isScreenOn",false) }
            }
        }

        context.startService(serviceIntent)
    }
}
