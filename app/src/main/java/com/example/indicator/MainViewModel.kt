package com.example.indicator

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.text.isDigitsOnly
import androidx.lifecycle.AndroidViewModel
import com.example.indicator.ui.OptionItem

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val notificationHelper = NotificationHelper(getApplication())

    var iconNumberInput by mutableStateOf("0")
        private set

    var minuteNumberInput by mutableStateOf("30")
        private set

    private var circlingNumberInput by mutableStateOf("8")

    private var blinkingNumberInput by mutableStateOf("3")

    var isMessageChecked by mutableStateOf(false)

    var isAnimationChecked by mutableStateOf(false)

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

    fun setSelectedAnimation(animation: String) {
        _selectedAnimation.value = animation
    }

    fun setSelectedColorTheme(colorTheme: String) {
        _selectedColorTheme.value = colorTheme
    }

    fun updateTextFieldValue(desc: String,newValue: String) {
        val filteredValue = newValue.filter { it.isDigit() }
        _animationOptions = _animationOptions.map { option ->
            if (option.desc == desc) option.copy(textFieldValue = filteredValue) else option
        }
    }

}