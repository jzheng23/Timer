package com.example.indicator

import android.app.Application
import android.content.Intent
import android.provider.Settings
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.app.NotificationManagerCompat
import androidx.core.text.isDigitsOnly
import androidx.lifecycle.AndroidViewModel
import com.example.indicator.ui.OptionItem

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val notificationHelper = NotificationHelper(getApplication())
//
//    private val _isNotificationEnabled = mutableStateOf(
//        MyPermissionManager.checkNotificationPermission(getApplication())
//    )
//    var isNotificationEnabled: Boolean
//        get() = _isNotificationEnabled.value
//        private set(value) {
//            _isNotificationEnabled.value = value
//            saveNotificationStatus(value)
//        }
//
//    private fun saveNotificationStatus(isEnabled: Boolean) {
//        MyPermissionManager.grantNotificationPermission(getApplication())
//    }
//
//    fun setNotificationStatus(enabled: Boolean) {
//        isNotificationEnabled = enabled
//    }

    var iconNumberInput by mutableStateOf("0")
        private set

    var minuteNumberInput by mutableStateOf("30")
        private set

    private var circlingNumberInput by mutableStateOf("8")

    private var blinkingNumberInput by mutableStateOf("3")

    private var _isMessageEnabled = mutableStateOf(
        MyPreferenceManager.getBoolean(getApplication(), "is_message_enabled")
    )

    var isMessageEnabled: Boolean
        get() = _isMessageEnabled.value
        private set (value) {
            _isMessageEnabled.value = value
            saveMessageStatus(value)
        }

    private fun saveMessageStatus(isEnabled: Boolean) {
        MyPreferenceManager.setBoolean(getApplication(), "is_message_enabled", isEnabled)
    }

    fun setMessageStatus(enabled: Boolean) {
        isMessageEnabled = enabled
    }

    private var _isAnimationEnabled = mutableStateOf(
        MyPreferenceManager.getBoolean(getApplication(), "is_animation_enabled")
    )
    var isAnimationEnabled: Boolean
        get() = _isAnimationEnabled.value
        private set(value) {
            _isAnimationEnabled.value = value
            saveAnimationStatus(value)
        }

    private fun saveAnimationStatus(isEnabled: Boolean) {
        MyPreferenceManager.setBoolean(getApplication(), "is_animation_enabled", isEnabled)
    }

    fun setAnimationStatus(enabled: Boolean) {
        isAnimationEnabled = enabled
    }

    private val _selectedAnimation = mutableStateOf("Circling")
    val selectedAnimation: String
        get() = _selectedAnimation.value

    private val _selectedColorTheme = mutableStateOf("White/black to red")
    val selectedColorTheme: String
        get() = _selectedColorTheme.value

    val colorThemes = listOf(
        "White/black to red",
        "Transparent to white/black",
        "Always white/black"
    )

    private var _animationOptions by mutableStateOf(listOf(
        OptionItem("Circling", "Test", circlingNumberInput, "8 phases"),
        OptionItem("Blinking", "Test", blinkingNumberInput, "3 times")
    ))
    val animationOptions: List<OptionItem> get() = _animationOptions

    fun updateIconInput(input: String) {
        iconNumberInput = input.filter { input.isDigitsOnly() }
    }

    fun updateMinuteInput(input: String) {
        minuteNumberInput = input.filter { input.isDigitsOnly() }
        MyPreferenceManager.setInt(getApplication(), "minute_of_message", minuteNumberInput.toIntOrNull() ?: 0)
    }

    fun showNotification() {
        val number = iconNumberInput.toIntOrNull() ?: 0
        notificationHelper.showNotification(number)
    }

    fun showAnimation(option: String) {
        val selectedOption = _animationOptions.find { it.desc == option }
        val extraParam = selectedOption?.textFieldValue?.toIntOrNull() ?: 0
        when (option) {
            "Circling" -> showCirclingAnimation(extraParam)
            "Blinking" -> showBlinkingAnimation(extraParam)
        }
    }

    private fun showCirclingAnimation(phases: Int) {
        val number = iconNumberInput.toIntOrNull() ?: 0
        notificationHelper.showCirclingAnimation(number, phases)
    }

    private fun showBlinkingAnimation(times: Int) {
        val number = iconNumberInput.toIntOrNull() ?: 0
        notificationHelper.showBlinkingAnimation(number, times)
    }

    fun clearNotification() {
        notificationHelper.clearNotification()
    }

    fun showToastMessage() {
        showMessage(getApplication(), minuteNumberInput.toIntOrNull() ?: 0)
    }

    fun setSelectedAnimation(animation: String = "Circling") {
        _selectedAnimation.value = animation
        MyPreferenceManager.setString(getApplication(), "selected_animation", animation)
        Log.d("Animation", animation)
    }

    fun setSelectedColorTheme(colorTheme: String) {
        _selectedColorTheme.value = colorTheme
        MyPreferenceManager.setString(getApplication(), "selected_color_theme", colorTheme)
        Log.d("ColorTheme", colorTheme)
    }

    fun updateTextFieldValue(desc: String,newValue: String) {
        val filteredValue = newValue.filter { it.isDigit() }
        _animationOptions = _animationOptions.map { option ->
            if (option.desc == desc) option.copy(textFieldValue = filteredValue) else option
        }
        when (desc) {
            "Circling" -> MyPreferenceManager.setInt(getApplication(), "circling_phases", filteredValue.toIntOrNull() ?: 0)
            "Blinking" -> MyPreferenceManager.setInt(getApplication(), "blinking_times", filteredValue.toIntOrNull() ?: 0)
        }
    }

}