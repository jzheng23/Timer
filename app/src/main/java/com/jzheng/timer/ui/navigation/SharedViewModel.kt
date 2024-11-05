package com.jzheng.timer.ui.navigation

import android.app.Application
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.CombinedVibration
import android.os.VibrationEffect
import android.util.Log
import android.widget.Toast
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.jzheng.timer.tools.NotificationHelper
import com.jzheng.timer.R
import com.jzheng.timer.data.SettingsChangeLogger
import com.jzheng.timer.tools.MyPreferenceManager
import kotlin.reflect.KProperty

class SharedViewModel(application: Application) : AndroidViewModel(application) {

    private val context = getApplication<Application>()
    private val notificationHelper = NotificationHelper(getApplication())
    private val userId = MyPreferenceManager.getString(context, "UID", "")
    private val uidValid = MyPreferenceManager.getBoolean(context, "UID_valid", false)

    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    val options = listOf(
        "Only once at the threshold",
        "Every minute after the threshold",
        "Never/disabled"
    )
    var survey1ConfirmCode by mutableStateOf("")
    var survey1ConfirmCode2 by mutableStateOf("")

    var isColorTested by mutableStateOf(false)
    var isAnimationTested by mutableStateOf(false)
    var isMessageTested by mutableStateOf(false)
    var isSoundTested by mutableStateOf(false)
    var isVibrationTested by mutableStateOf(false)
    var isAllTested by mutableStateOf(false)
    var isConfirmed by mutableStateOf(false)
    var isTutorial1Completed by mutableStateOf(false)
    var isSurvey1Completed by mutableStateOf(
        MyPreferenceManager.getBoolean(
            context,
            context.getString(R.string.survey1_completed),
            false
        )
    )
    var isSurvey2Completed by mutableStateOf(false)
    var isSurvey3Completed by mutableStateOf(false)
    var isSurvey4Completed by mutableStateOf(false)

    var dayCount by mutableIntStateOf(1)

    val weekCount by derivedStateOf {
        calculateWeek(dayCount)
    }

    val dayCountInWeek by derivedStateOf {
        calculateDay(dayCount)
    }

    val instructionText by derivedStateOf {
        val newText = when {
            dayCount > 21 -> "Please complete Survey 4."
            dayCount <= 21 && isConfirmed -> "Everything is set."
            isSurvey3Completed -> "Please complete Transition Tutorial."
            dayCount > 14 -> "Please complete Survey 3."
            dayCount <= 14 && isTutorial1Completed -> "Everything is set."
            isSurvey2Completed -> "Please complete Tutorial 1."
            dayCount > 7 -> "Please complete Survey 2."
            !isSurvey1Completed -> "Please complete Survey 1."
            else -> "Everything is set."
        }
        Log.d("InstructionText", "instructionText updated: $newText")
        newText
    }
    private fun createState(
        settingName: String,
        initialValue: Int
    ) = if (uidValid) {
        ObservedMutableIntState(userId, settingName, initialValue)
    } else {
        RegularMutableIntState(initialValue)
    }

    var isColorEnabled by createState("isColorEnabled", 0)
    var isYellowEnabled by createState("isYellowEnabled", 0)
    var messageFrequency by createState("messageFrequency", 0)
    var animationFrequency by createState("animationFrequency", 0)
    var soundFrequency by createState("soundFrequency", 0)
    var vibrationFrequency by createState("vibrationFrequency", 0)

    var thresholdInMinute by createState(
        "thresholdInMinute",
        MyPreferenceManager.getInt(
            context,
            context.getString(R.string.threshold_in_minute),
            5
        )
    )

    var selectedAnimation by createState(
        "selectedAnimation",
        when (MyPreferenceManager.getString(
            context,
            context.getString(R.string.selected_animation),
            "Blinking"
        )) {
            "Blinking" -> 0
            else -> 1
        }
    )

    fun testColor() {
        MyPreferenceManager.setString(
            context,
            context.getString(R.string.selected_color_theme),
            context.getString(R.string.color_theme_WR),
        )
        notificationHelper.showNotification(99, true)
    }

    fun showStaticNotification() {
        notificationHelper.showStaticNotification()
    }

    fun saveColorTheme(themeIndex: Int) {
        val themeKey = context.getString(R.string.selected_color_theme)
        when (themeIndex) {
            0 -> {
                MyPreferenceManager.setString(
                    context,
                    themeKey,
                    context.getString(R.string.color_theme_AW)
                )
            }

            1 -> {
                MyPreferenceManager.setString(
                    context,
                    themeKey,
                    context.getString(R.string.color_theme_WR)
                )
            }

            2 -> {
                MyPreferenceManager.setString(
                    context,
                    themeKey,
                    context.getString(R.string.color_theme_WY)
                )
            }

            3 -> {
                MyPreferenceManager.setString(
                    context,
                    themeKey,
                    context.getString(R.string.rainbow)
                )
            }

            else -> {
            }
        }
        notificationHelper.showNotification(99, true)
    }

    fun testAnimation() {
        if (MyPreferenceManager.getString(
                context,
                context.getString(R.string.selected_animation)
            ) == "Circling"
        ) {
            notificationHelper.showCirclingAnimation(99, 8)
        } else {
            notificationHelper.showBlinkingAnimation(99, 3)
        }
    }

    fun saveSelectedAnimation(animation: String) {
        selectedAnimation = when (animation) {
            "Blinking" -> 0
            else -> 1
        }
        MyPreferenceManager.setString(
            context,
            context.getString(R.string.selected_animation),
            animation
        )
    }

    fun testMessage() {
        Toast.makeText(
            context,
            "Hey, you have been using your phone for $thresholdInMinute minutes!",
            Toast.LENGTH_SHORT
        )
            .show()
    }

    fun saveMessageFrequency(selectedOption: String) {
        messageFrequency = getOptionIndex(selectedOption)
        MyPreferenceManager.setString(
            context,
            context.getString(R.string.toast_setting),
            selectedOption
        )
    }

    fun saveAnimationFrequency(selectedOption: String) {
        animationFrequency = getOptionIndex(selectedOption)
        MyPreferenceManager.setString(
            context,
            context.getString(R.string.animation_setting),
            selectedOption
        )
    }

    fun saveSoundFrequency(selectedOption: String) {
        soundFrequency = getOptionIndex(selectedOption)
        MyPreferenceManager.setString(
            context,
            context.getString(R.string.sound_setting),
            selectedOption
        )
    }

    fun saveVibrationFrequency(selectedOption: String) {
        vibrationFrequency = getOptionIndex(selectedOption)
        MyPreferenceManager.setString(
            context,
            context.getString(R.string.vibration_setting),
            selectedOption
        )
    }

    fun checkRingerMode(): Int {
        return audioManager.ringerMode
    }

    fun testSound() {
        val notificationSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        val ringtone = RingtoneManager.getRingtone(context, notificationSound)
        ringtone.play()
    }

    @Suppress("DEPRECATION")
    fun testVibration() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager =
                context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as android.os.VibratorManager
            val effect = VibrationEffect.createWaveform(longArrayOf(0, 100, 200, 300), -1)
            val combinedVibration = CombinedVibration.createParallel(effect)
            vibratorManager.vibrate(combinedVibration)
        } else {
            val vibrator =
                context.getSystemService(Context.VIBRATOR_SERVICE) as android.os.Vibrator
            vibrator.vibrate(longArrayOf(0, 100, 200, 300), -1)
        }
    }

    fun saveThresholdInMinute() {
        val minutes = thresholdInMinute
        MyPreferenceManager.setInt(
            context,
            context.getString(R.string.threshold_in_minute),
            minutes
        )
    }

    fun checkSoundProfile(): String {
        return when (audioManager.ringerMode) {
            AudioManager.RINGER_MODE_SILENT -> "Phone is in silent mode"
            AudioManager.RINGER_MODE_VIBRATE -> "Phone is in vibrate mode"
            AudioManager.RINGER_MODE_NORMAL -> "Phone is in normal mode"
            else -> "Unknown mode"
        }
    }

    fun openVideo() {
        val url = context.getString(R.string.url_ringer_mode)
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            context.startActivity(intent)
        } catch (e: Exception) {
            // Handle the exception when no Activity can handle the Intent
        }
    }


    private fun calculateWeek(input: Int): Int {
        return when (input) {
            in 1..7 -> 1
            in 8..14 -> 2
            in 15..22 -> 3
            else -> throw IllegalArgumentException("Input must be between 1 and 21")
        }
    }

    private fun calculateDay(number: Int): Int {
        val residual = number % 7
        return if (residual == 0) 7 else residual
    }

    private fun getOptionIndex(selectedOption: String): Int {
        return when (selectedOption) {
            options[0] -> 0
            options[1] -> 1
            options[2] -> 2
            else -> 0
        }
    }
}

class SharedViewModelFactory(private val application: Application) :
    ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SharedViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return SharedViewModel(application) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

interface IntStateDelegate {
    operator fun getValue(thisRef: Any?, property: KProperty<*>): Int
    operator fun setValue(thisRef: Any?, property: KProperty<*>, value: Int)
}

class ObservedMutableIntState(
    private val userId: String,
    private val settingName: String,
    initialValue: Int
) : IntStateDelegate {
    private val state = mutableIntStateOf(initialValue)

    override operator fun getValue(thisRef: Any?, property: KProperty<*>): Int {
        return state.intValue
    }

    override operator fun setValue(thisRef: Any?, property: KProperty<*>, value: Int) {
        if (state.intValue != value) {
            state.intValue = value
            SettingsChangeLogger.logSettingChange(userId, settingName, value)

        }
    }
}

class RegularMutableIntState(initialValue: Int) : IntStateDelegate {
    private val state = mutableIntStateOf(initialValue)

    override operator fun getValue(thisRef: Any?, property: KProperty<*>): Int {
        return state.intValue
    }

    override operator fun setValue(thisRef: Any?, property: KProperty<*>, value: Int) {
        state.intValue = value
    }
}