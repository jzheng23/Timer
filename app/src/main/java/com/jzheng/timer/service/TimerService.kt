package com.jzheng.timer.service

import android.app.Service
import android.content.Intent
import android.content.IntentFilter
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import com.jzheng.timer.R
import com.jzheng.timer.data.Constants.UPDATE_INTERVAL
import com.jzheng.timer.receiver.ScreenStateReceiver
import com.jzheng.timer.tools.MyPreferenceManager
import com.jzheng.timer.tools.NotificationHelper
import com.jzheng.timer.tools.showMessage

class TimerService : Service() {
    private lateinit var notificationHelper: NotificationHelper
    private val handler = Handler(Looper.getMainLooper())
    private var startTime: Long = 0
    private val screenStateReceiver = ScreenStateReceiver()
    private val updatePeriod = 1000L * UPDATE_INTERVAL

    private val runnable = object : Runnable {
        override fun run() {
            val context = this@TimerService
            val currentTime = System.currentTimeMillis()
            val minutesPassed = ((currentTime - startTime) / updatePeriod).toInt()
            val thresholdInMinutes = MyPreferenceManager.getInt(
                context,
                context.getString(R.string.threshold_in_minute),
                99
            )
            val soundEnabled = MyPreferenceManager.getInt(
                context,
                context.getString(R.string.sound_setting),2
            )
            val vibrationEnabled = MyPreferenceManager.getInt(
                context,
                context.getString(R.string.vibration_setting),2
            )

            val combinationOfSoundAndVibration = soundEnabled * 10 + vibrationEnabled

//            notificationHelper.showNotification(minutesPassed)

            when(
                combinationOfSoundAndVibration
            ) {
                0 -> { //00
                    if (minutesPassed == thresholdInMinutes) {
                        notificationHelper.showNotification(minutesPassed,
                            soundEnabled = true,
                            vibrationEnabled = true
                        )
                    }
                }
                1 ->{ //01
                    if (minutesPassed == thresholdInMinutes) {
                        notificationHelper.showNotification(minutesPassed,
                            soundEnabled = true,
                            vibrationEnabled = true
                        )
                    }
                    if (minutesPassed > thresholdInMinutes) {
                        notificationHelper.showNotification(minutesPassed,
                            soundEnabled = false,
                            vibrationEnabled = true
                        )
                    }
                }
                2 -> { //02
                    if (minutesPassed == thresholdInMinutes) {
                        notificationHelper.showNotification(minutesPassed,
                            soundEnabled = true,
                            vibrationEnabled = false
                        )
                    }
                }
                10 -> {
                    if (minutesPassed == thresholdInMinutes) {
                        notificationHelper.showNotification(minutesPassed,
                            soundEnabled = true,
                            vibrationEnabled = true
                        )
                    }
                    if (minutesPassed > thresholdInMinutes) {
                        notificationHelper.showNotification(minutesPassed,
                            soundEnabled = true,
                            vibrationEnabled = false
                        )
                    }
                }
                11 -> {
                    if (minutesPassed >= thresholdInMinutes) {
                        notificationHelper.showNotification(
                            minutesPassed,
                            soundEnabled = true,
                            vibrationEnabled = true
                        )
                    }
                }
                12 -> {
                    if (minutesPassed >= thresholdInMinutes) {
                        notificationHelper.showNotification(
                            minutesPassed,
                            soundEnabled = true,
                            vibrationEnabled = false
                        )
                    }
                }
                20 -> {
                    if (minutesPassed == thresholdInMinutes) {
                        notificationHelper.showNotification(
                            minutesPassed,
                            soundEnabled = false,
                            vibrationEnabled = true
                        )
                    }
                }
                21 -> {
                    if (minutesPassed >= thresholdInMinutes) {
                        notificationHelper.showNotification(
                            minutesPassed,
                            soundEnabled = false,
                            vibrationEnabled = true
                        )
                    }
                }
                22 -> {
                    if (minutesPassed >= thresholdInMinutes) {
                        notificationHelper.showNotification(
                            minutesPassed,
                            soundEnabled = false,
                            vibrationEnabled = true
                        )
                    }
                }
                else -> notificationHelper.showNotification(minutesPassed)
            }

            when (
                MyPreferenceManager.getInt(
                    context,
                    context.getString(R.string.animation_setting),
                    2
                )
            ) {
                0 -> {
                    if (minutesPassed == thresholdInMinutes) {
                        notificationHelper.showAnimation(minutesPassed)
                    }
                }
                1 -> {
                    if (minutesPassed >= thresholdInMinutes) {
                        notificationHelper.showAnimation(minutesPassed)
                    }
                }
                2 -> {}
            }

            when(
                MyPreferenceManager.getInt(
                    context,
                    context.getString(R.string.toast_setting),
                    2
                )
            ){
                0 -> {
                    if (minutesPassed == thresholdInMinutes) {
                        showMessage(context, minutesPassed)
                    }
                }
                1 -> {
                    if (minutesPassed >= thresholdInMinutes) {
                        showMessage(context, minutesPassed)
                    }
                }
                2 -> {}
            }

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
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val isScreenOn: Boolean = intent?.getBooleanExtra("isScreenOn", false) ?: false
        updateNotification(isScreenOn)
        return START_STICKY
    }

    private fun updateNotification(isScreenOn: Boolean) {
        // Your notification update logic here
        if (isScreenOn) {
//            handler.removeCallbacks(runnableLock)
            if (MyPreferenceManager.getBoolean(this, getString(R.string.is_timer_enabled))) {
                startTime = System.currentTimeMillis()
                handler.post(runnable)
            } else {
                notificationHelper.showStaticNotification()
            }
        } else {
            handler.removeCallbacks(runnable)
            notificationHelper.showStaticNotification()
        }
    }

    override fun onDestroy() {
        handler.removeCallbacks(runnable)
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

}