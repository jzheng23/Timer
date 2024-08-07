package com.example.indicator

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.widget.Toast
import androidx.core.app.NotificationCompat

class TimerService : Service() {
    private val handler = Handler(Looper.getMainLooper())
    private var startTime: Long = 0

    private val runnable = object : Runnable {
        override fun run() {
            val updatePeriod = 10000f
            val currentTime = System.currentTimeMillis()
            val minutesPassed = ((currentTime - startTime) / updatePeriod).toInt()
            NotificationHelper(this@TimerService).showNotification(minutesPassed)
            if (minutesPassed == 30) {
                Toast.makeText(this@TimerService, "Hey, you have been using for 30 minutes!", Toast.LENGTH_LONG).show()
            }
            handler.postDelayed(this, updatePeriod.toLong()) // Update every minute
        }
    }

    override fun onCreate() {
        super.onCreate()
        startForeground(1, createForegroundNotification())
    }
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startTime = System.currentTimeMillis()
        handler.post(runnable)
        return START_STICKY
    }

    override fun onDestroy() {
        handler.removeCallbacks(runnable)
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createForegroundNotification(): Notification {
        val channelId = "default"

        val channel = NotificationChannel(
            channelId,
            "Default Channel",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            setShowBadge(false)
            setSound(null, null)
            enableVibration(false)
            enableLights(false)
        }
        (getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager)
            .createNotificationChannel(channel)


        return NotificationCompat.Builder(this, channelId)
            .setContentTitle("Timer Service")
            .setContentText("Service is running in the foreground")
            .setSmallIcon(createIcon(
                0))
            .setOngoing(true)
            .setSilent(true)
            .setColor(Color.WHITE)
            .build()
    }

}
