package com.jzheng.timer.service

import android.app.Service
import android.content.Intent
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import com.jzheng.timer.NotificationHelper
import com.jzheng.timer.R
import com.jzheng.timer.showMessage
import com.jzheng.timer.tools.MyPreferenceManager

class TimerService : Service() {
    private lateinit var notificationHelper: NotificationHelper
    private val handler = Handler(Looper.getMainLooper())
    private var startTime: Long = 0

    private val runnable = object : Runnable {
        override fun run() {
            val context = this@TimerService
            val updatePeriod = 1000L * MyPreferenceManager.getInt(
                context,
                context.getString(R.string.update_interval),
                60
            )
            val currentTime = System.currentTimeMillis()
            val minutesPassed = ((currentTime - startTime) / updatePeriod).toInt()

            notificationHelper.showNotification(minutesPassed, true)
            if (MyPreferenceManager.getBoolean(
                    context,
                    context.getString(R.string.is_animation_enabled)
                )
            ) {
                when (MyPreferenceManager.getString(
                    context,
                    context.getString(R.string.selected_animation),
                    "Circling"
                )) {
                    "Blinking" -> notificationHelper.showBlinkingAnimation(
                        minutesPassed,
                        MyPreferenceManager.getInt(
                            context,
                            context.getString(R.string.blinking_times),
                            3
                        )
                    )

                    "Circling" -> notificationHelper.showCirclingAnimation(
                        minutesPassed,
                        MyPreferenceManager.getInt(
                            context,
                            context.getString(R.string.circling_phases),
                            8
                        )
                    )
                    else -> {
                    }
                }
            }
            if (MyPreferenceManager.getBoolean(
                    context,
                    context.getString(R.string.is_message_enabled)
                ) && minutesPassed == MyPreferenceManager.getInt(
                    context,
                    context.getString(R.string.minute_of_message),
                    30
                )
            ) {
                showMessage(context)
            }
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