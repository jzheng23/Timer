package com.jzheng.timer.service

import android.app.Service
import android.content.Intent
import android.content.IntentFilter
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.view.WindowManager
import com.jzheng.timer.R
import com.jzheng.timer.receiver.ScreenStateReceiver
import com.jzheng.timer.tools.DisplayStateMonitor
import com.jzheng.timer.tools.MyPreferenceManager
import com.jzheng.timer.tools.NotificationHelper
import com.jzheng.timer.tools.showMessage

class TimerService : Service() {
    private lateinit var notificationHelper: NotificationHelper
    private val handler = Handler(Looper.getMainLooper())
    private var startTime: Long = 0
    private val screenStateReceiver = ScreenStateReceiver()


    private val runnable = object : Runnable {
        override fun run() {
            val context = this@TimerService
            val updatePeriod = 1000L * MyPreferenceManager.getInt(
                context, context.getString(R.string.update_interval), 60
            )
            val currentTime = System.currentTimeMillis()
            val minutesPassed = ((currentTime - startTime) / updatePeriod).toInt()

            notificationHelper.showNotification(minutesPassed, true)
            if (
                (MyPreferenceManager.getBoolean(
                    context, context.getString(R.string.is_animation_enabled)
                ) && (minutesPassed % MyPreferenceManager.getInt(
                    context,
                    context.getString(R.string.animation_interval), 1
                )) == 0)
            ) {
                when (MyPreferenceManager.getString(
                    context, context.getString(R.string.selected_animation), "Circling"
                )) {
                    "Blinking" -> notificationHelper.showBlinkingAnimation(
                        minutesPassed, MyPreferenceManager.getInt(
                            context, context.getString(R.string.blinking_times), 3
                        )
                    )

                    "Circling" -> notificationHelper.showCirclingAnimation(
                        minutesPassed, MyPreferenceManager.getInt(
                            context, context.getString(R.string.circling_phases), 8
                        )
                    )

                    else -> {
                    }
                }
            }
            if (MyPreferenceManager.getBoolean(
                    context, context.getString(R.string.is_message_enabled)
                ) && minutesPassed == MyPreferenceManager.getInt(
                    context, context.getString(R.string.minute_of_message), 30
                )
            ) {
                showMessage(context)
            }
            handler.postDelayed(this, updatePeriod) // Update every minute
        }
    }

    private val runnableLock = object : Runnable {
        override fun run() {
            val context = this@TimerService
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

        registerReceiver(screenStateReceiver, IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_SCREEN_OFF)
        })
        val monitor = DisplayStateMonitor(this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val isScreenOn: Boolean = intent?.getBooleanExtra("isScreenOn", false) ?: false
        updateNotification(isScreenOn)
        return START_STICKY
    }

    private fun updateNotification(isScreenOn: Boolean) {
        // Your notification update logic here
        if (isScreenOn) {
            handler.removeCallbacks(runnableLock)
            if (MyPreferenceManager.getBoolean(this, getString(R.string.is_timer_enabled))) {
                startTime = System.currentTimeMillis()
                handler.post(runnable)
            } else {
                notificationHelper.showStaticNotification()
            }
        } else {
            handler.removeCallbacks(runnable)
            if (MyPreferenceManager.getBoolean(this, getString(R.string.is_lock_timer_enabled))) {
                startTime = System.currentTimeMillis()
                handler.post(runnableLock)
            } else {
                notificationHelper.showStaticNotification()
            }
        }
    }

    override fun onDestroy() {
        handler.removeCallbacks(runnable)
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

}