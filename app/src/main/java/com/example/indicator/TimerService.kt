package com.example.indicator

import android.app.Service
import android.content.Intent
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.widget.Toast

class TimerService : Service() {
    private lateinit var notificationHelper: NotificationHelper
    private val handler = Handler(Looper.getMainLooper())
    private var startTime: Long = 0

    private val runnable = object : Runnable {
        override fun run() {
            val updatePeriod = 60000f
            val currentTime = System.currentTimeMillis()
            val minutesPassed = ((currentTime - startTime) / updatePeriod).toInt()
            NotificationHelper(this@TimerService).showNotification(minutesPassed)
            if (minutesPassed == 30) {
                Toast.makeText(
                    this@TimerService,
                    "Hey, you have been using for 30 minutes!",
                    Toast.LENGTH_LONG
                ).show()
            }
            handler.postDelayed(this, updatePeriod.toLong()) // Update every minute
        }
    }

    override fun onCreate() {
        super.onCreate()
        notificationHelper = NotificationHelper(this)
        startForeground(1, notificationHelper.createForegroundNotification())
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

}
