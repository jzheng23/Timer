package com.jzheng.timer.navigation

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.media.RingtoneManager
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.app.NotificationCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.jzheng.timer.NotificationHelper
import com.jzheng.timer.R
import com.jzheng.timer.tools.MyPreferenceManager

class TutorialScreenViewModel(application: Application) : AndroidViewModel(application) {
    private val context = getApplication<Application>()
    private val notificationHelper = NotificationHelper(getApplication())

    val options = listOf(
        "Only once at the threshold",
        "Every minute after the threshold",
        "Never/disabled"
    )

    var isColorTested by mutableStateOf(false)
    var isAnimationTested by mutableStateOf(false)
    var isMessageTested by mutableStateOf(false)
    var isSoundTested by mutableStateOf(false)
    var isVibrationTested by mutableStateOf(false)
    var isThresholdSet by mutableStateOf(false)

    var isColorEnabled by mutableStateOf(true)
    var messageFrequency by mutableStateOf(options[0])
    var animationFrequency by mutableStateOf(options[0])
    var soundFrequency by mutableStateOf(options[0])
    var vibrationFrequency by mutableStateOf(options[0])

    var thresholdInMinute by mutableStateOf(
        MyPreferenceManager.getInt(
            context,
            context.getString(R.string.threshold_in_minute),
            12
        ).toString()
    )

    fun testColor() {
        MyPreferenceManager.setString(
            context,
            context.getString(R.string.selected_color_theme),
            context.getString(R.string.color_theme_WR),
        )
        notificationHelper.showNotification(99, true)
    }

    fun saveColorTheme(isEnabled: Boolean) {
        isColorEnabled = isEnabled
        MyPreferenceManager.setString(
            context,
            context.getString(R.string.selected_color_theme),
            if (isEnabled) context.getString(R.string.color_theme_WR) else context.getString(R.string.color_theme_AW)
        )
    }

    fun testAnimation() {
        notificationHelper.showBlinkingAnimation(99, 3)
    }

    fun testMessage() {
        Toast.makeText(context, context.getString(R.string.toast_message), Toast.LENGTH_SHORT)
            .show()
    }

    fun saveMessageFrequency(selectedOption: String) {
        messageFrequency = selectedOption
        MyPreferenceManager.setString(
            context,
            context.getString(R.string.toast_setting),
            selectedOption
        )
    }

    fun saveAnimationFrequency(selectedOption: String) {
        animationFrequency = selectedOption
        MyPreferenceManager.setString(
            context,
            context.getString(R.string.animation_setting),
            selectedOption
        )
    }

    fun saveSoundFrequency(selectedOption: String) {
        soundFrequency = selectedOption
        MyPreferenceManager.setString(
            context,
            context.getString(R.string.sound_setting),
            selectedOption
        )
    }

    fun saveVibrationFrequency(selectedOption: String) {
        vibrationFrequency = selectedOption
        MyPreferenceManager.setString(
            context,
            context.getString(R.string.vibration_setting),
            selectedOption
        )
    }

    fun testSound() {
        val notificationSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        val ringtone = RingtoneManager.getRingtone(context, notificationSound)
        ringtone.play()
    }

    fun testVibration() {
        val channel = NotificationChannel(
            "vibration test",
            "Vib Channel",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            // Default vibration pattern
            setShowBadge(false)
            setSound(null, null)
            vibrationPattern = longArrayOf(0, 100, 200, 300)
            enableVibration(true)
            enableLights(true)
        }
        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.createNotificationChannel(channel)

        val notification = NotificationCompat.Builder(context, "vibration test")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setVibrate(longArrayOf(0, 100, 200, 300)) //
            .setAutoCancel(true)
            .build()

        notificationManager.notify(2, notification)
    }


    fun saveThresholdInMinute() {
        val minutes = thresholdInMinute.toIntOrNull() ?: 0
        MyPreferenceManager.setInt(
            context,
            context.getString(R.string.threshold_in_minute),
            minutes
        )
    }

}

class TutorialScreenViewModelFactory(private val application: Application) :
    ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TutorialScreenViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return TutorialScreenViewModel(application) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}