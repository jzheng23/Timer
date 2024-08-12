package com.jzheng.timer

import android.app.Application
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.text.isDigitsOnly
import androidx.lifecycle.AndroidViewModel
import com.jzheng.timer.tools.MyPreferenceManager
import com.jzheng.timer.ui.OptionItem

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val notificationHelper = NotificationHelper(getApplication())

    var iconNumberInput by mutableStateOf("0")
        private set

    var minuteNumberInput by mutableStateOf("30")
        private set

    var updateIntervalInput by mutableStateOf("60")

    private var circlingNumberInput by mutableStateOf("8")

    private var blinkingNumberInput by mutableStateOf("3")

//    private var reverseBlinkingNumberInput by mutableStateOf("3")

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

    private val _selectedColorTheme = mutableStateOf("Always white/black")
    val selectedColorTheme: String
        get() = _selectedColorTheme.value

    val colorThemes = listOf(
        "Always white/black",
        "White/black to red",
        "Transparent to white/black",
    )

    private var _animationOptions by mutableStateOf(listOf(
        OptionItem("Circling", "Test", circlingNumberInput, "phases"),
        OptionItem("Blinking", "Test", blinkingNumberInput, "times"),
//        OptionItem("R-Blinking", "Test", reverseBlinkingNumberInput,"times"),
    ))
    val animationOptions: List<OptionItem> get() = _animationOptions

    fun updateIconInput(input: String) {
        iconNumberInput = input.filter { input.isDigitsOnly() }
    }

    fun updateMinuteInput(input: String) {
        minuteNumberInput = input.filter { input.isDigitsOnly() }
        MyPreferenceManager.setInt(getApplication(), "minute_of_message", minuteNumberInput.toIntOrNull() ?: 0)
    }

    fun saveUpdateIntervalInput() {
        MyPreferenceManager.setInt(getApplication(), "update_interval", updateIntervalInput.toIntOrNull() ?: 0)
    }

    fun showNotification() {
        val number = iconNumberInput.toIntOrNull() ?: 0
        notificationHelper.showNotification(number, true)
//        notificationHelper.showNotificationMiniReverse(number)
    }

    fun showAnimation(option: String) {
        val selectedOption = _animationOptions.find { it.desc == option }
        val extraParam = selectedOption?.textFieldValue?.toIntOrNull() ?: 0
        when (option) {
            "Circling" -> showCirclingAnimation(extraParam)
            "Blinking" -> showBlinkingAnimation(extraParam)
//            "R-Blinking" -> showReverseBlinkingAnimation(extraParam)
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

    private fun showReverseBlinkingAnimation(times: Int) {
        val number = iconNumberInput.toIntOrNull() ?: 0
        notificationHelper.showReverseBlinkingAnimation(number, times)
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
//            "R-Blinking" -> MyPreferenceManager.setInt(getApplication(), "reverse_blinking_times", filteredValue.toIntOrNull() ?: 0)
        }
    }

}