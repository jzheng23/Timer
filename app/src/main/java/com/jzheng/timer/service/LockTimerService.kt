package com.jzheng.timer.service

import android.app.Service
import android.content.Intent
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import com.jzheng.timer.NotificationHelper
import com.jzheng.timer.R
import com.jzheng.timer.tools.MyPreferenceManager

class LockTimerService : Service() {
    private lateinit var notificationHelper: NotificationHelper
    private val handler = Handler(Looper.getMainLooper())
    private var startTime: Long = 0

    private val runnable = object : Runnable {
        override fun run() {
            val context = this@LockTimerService
            val updatePeriod = 1000L * MyPreferenceManager.getInt(
                context,
                context.getString(R.string.update_interval),
                60
            )
            val currentTime = System.currentTimeMillis()
            val minutesPassed = ((currentTime - startTime) / updatePeriod).toInt()
            notificationHelper.showNotification(minutesPassed)
            handler.postDelayed(this, updatePeriod) // Update every minute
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