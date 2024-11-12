package com.jzheng.timer.service

import android.app.Service
import android.content.Intent
import android.content.IntentFilter
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.jzheng.timer.R
import com.jzheng.timer.receiver.ScreenStateReceiver

class MyForegroundService : Service() {
    private val screenStateReceiver = ScreenStateReceiver()

    companion object {
        const val NOTIFICATION_ID = 2 // Different from TimerService
    }

    override fun onCreate() {
        super.onCreate()
        val notification = NotificationCompat.Builder(this, "default")
            .setContentTitle("Screen Monitor Active")
            .setSmallIcon(R.drawable.timer)
            .build()

        startForeground(NOTIFICATION_ID, notification)

        registerReceiver(screenStateReceiver, IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_SCREEN_OFF)
        })
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_STICKY
    }

    override fun onDestroy() {
        unregisterReceiver(screenStateReceiver)
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}