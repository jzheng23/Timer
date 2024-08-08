package com.example.indicator

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.text.isDigitsOnly
import androidx.lifecycle.AndroidViewModel

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val notificationHelper = NotificationHelper(getApplication())

    var iconNumberInput by mutableStateOf("")
        private set

    var minuteNumberInput by mutableStateOf("")
        private set

    var isMessageChecked by mutableStateOf(false)

    var isAnimationChecked by mutableStateOf(false)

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

    fun showCirclingAnimation() {
        val number = iconNumberInput.toIntOrNull() ?: 0
        notificationHelper.showCirclingAnimation(number)
    }

    fun showBlinkingAnimation() {
        val number = iconNumberInput.toIntOrNull() ?: 0
        notificationHelper.showBlinkingAnimation(number)
    }

    fun clearNotification() {
        notificationHelper.clearNotification()
    }

    fun showToastMessage() {
        showMessage(getApplication(), minuteNumberInput.toIntOrNull() ?: 0)
    }
}