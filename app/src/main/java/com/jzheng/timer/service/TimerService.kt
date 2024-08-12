package com.jzheng.timer.service

import android.app.Service
import android.content.Intent
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import com.jzheng.timer.tools.MyPreferenceManager
import com.jzheng.timer.NotificationHelper
import com.jzheng.timer.showMessage

class TimerService : Service() {
    private lateinit var notificationHelper: NotificationHelper
    private val handler = Handler(Looper.getMainLooper())
    private var startTime: Long = 0

    private val runnable = object : Runnable {
        override fun run() {
            val context = this@TimerService
            val updatePeriod = 1000f * MyPreferenceManager.getInt(context, "update_interval", 60)
            val currentTime = System.currentTimeMillis()
            val minutesPassed = ((currentTime - startTime) / updatePeriod).toInt()
            NotificationHelper(context).showNotification(minutesPassed,true)
            if (MyPreferenceManager.getBoolean(context, "is_animation_enabled")) {
                when (MyPreferenceManager.getString(context, "selected_animation", "Circling")) {
                    "Blinking" -> NotificationHelper(context).showBlinkingAnimation(
                        minutesPassed,
                        MyPreferenceManager.getInt(context, "blinking_times", 3)
                    )
                    "Circling" -> NotificationHelper(context).showCirclingAnimation(
                        minutesPassed,
                        MyPreferenceManager.getInt(context, "circling_phases", 8)
                    )// Add more cases for other animations if needed
                    else -> {
                        // Handle the case where the selected animation is not recognized
                        // For example, you could show a default animation or log an error
                    }
                }
            }
            if (MyPreferenceManager.getBoolean(context, "is_message_enabled")) {
                if (minutesPassed == MyPreferenceManager.getInt(context, "message_time", 30)) {
                    showMessage(context)
                }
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

    override fun onTaskRemoved(rootIntent: Intent?) {
        val restartServiceIntent = Intent(applicationContext, this::class.java)
        restartServiceIntent.setPackage(packageName)
        startService(restartServiceIntent)
        super.onTaskRemoved(rootIntent)
    }

    override fun onBind(intent: Intent?): IBinder? = null

}