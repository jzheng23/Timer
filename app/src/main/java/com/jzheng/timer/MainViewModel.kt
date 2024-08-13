package com.jzheng.timer

import android.app.Application
import android.content.Intent
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.text.isDigitsOnly
import androidx.lifecycle.AndroidViewModel
import com.jzheng.timer.service.LockTimerService
import com.jzheng.timer.service.TimerService
import com.jzheng.timer.tools.MyPreferenceManager
import com.jzheng.timer.ui.OptionItem

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val notificationHelper = NotificationHelper(getApplication())

    var iconNumber by mutableStateOf("0")
        private set

    var messageAtMinute by mutableStateOf(
        MyPreferenceManager.getInt(
            getApplication(),
            getApplication<Application>().getString(R.string.minute_of_message),
            30
        )
            .toString()
    )
        private set

    var colorAtMinute by mutableStateOf(
        MyPreferenceManager.getInt(
            getApplication(),
            getApplication<Application>().getString(R.string.minute_of_color_change),
            30
        )
            .toString()
    )

    var updateIntervalInput by mutableStateOf(
        MyPreferenceManager.getInt(
            getApplication(),
            getApplication<Application>().getString(R.string.update_interval),
            60
        ).toString()
    )

    private var circlingNumberInput by mutableStateOf("8")

    private var blinkingNumberInput by mutableStateOf("3")

//    private var reverseBlinkingNumberInput by mutableStateOf("3")

    private var _isMessageEnabled = mutableStateOf(
        MyPreferenceManager.getBoolean(
            getApplication(),
            getApplication<Application>().getString(R.string.is_message_enabled)
        )
    )

    var isMessageEnabled: Boolean
        get() = _isMessageEnabled.value
        private set(value) {
            _isMessageEnabled.value = value
            saveMessageStatus(value)
        }

    private fun saveMessageStatus(isEnabled: Boolean) {
        MyPreferenceManager.setBoolean(
            getApplication(),
            getApplication<Application>().getString(R.string.is_message_enabled),
            isEnabled
        )
    }

    fun setMessageStatus(enabled: Boolean) {
        isMessageEnabled = enabled
    }

    private var _isAnimationEnabled = mutableStateOf(
        MyPreferenceManager.getBoolean(
            getApplication(),
            getApplication<Application>().getString(R.string.is_animation_enabled)
        )
    )
    var isAnimationEnabled: Boolean
        get() = _isAnimationEnabled.value
        private set(value) {
            _isAnimationEnabled.value = value
            saveAnimationStatus(value)
        }

    private fun saveAnimationStatus(isEnabled: Boolean) {
        MyPreferenceManager.setBoolean(
            getApplication(),
            getApplication<Application>().getString(R.string.is_animation_enabled), isEnabled
        )
    }

    fun setAnimationStatus(enabled: Boolean) {
        isAnimationEnabled = enabled
    }

    private var _isTimerEnabled = mutableStateOf(
        MyPreferenceManager.getBoolean(
            getApplication(),
            getApplication<Application>().getString(R.string.is_timer_enabled)
        )
    )

    var isTimerEnabled: Boolean
        get() = _isTimerEnabled.value
        private set(value) {
            _isTimerEnabled.value = value
            saveTimerStatus(value)
        }

    private fun saveTimerStatus(isEnabled: Boolean) {
        MyPreferenceManager.setBoolean(
            getApplication(),
            getApplication<Application>().getString(R.string.is_timer_enabled), isEnabled
        )
    }

    fun setTimerStatus(enabled: Boolean) {
        isTimerEnabled = enabled
    }

    private var _isLockTimerEnabled = mutableStateOf(
        MyPreferenceManager.getBoolean(
            getApplication(),
            getApplication<Application>().getString(R.string.is_lock_timer_enabled)
        )
    )

    var isLockTimerEnabled: Boolean
        get() = _isLockTimerEnabled.value
        private set(value) {
            _isLockTimerEnabled.value = value
            saveLockTimerStatus(value)
        }

    private fun saveLockTimerStatus(isEnabled: Boolean) {
        MyPreferenceManager.setBoolean(
            getApplication(),
            getApplication<Application>().getString(R.string.is_lock_timer_enabled), isEnabled
        )
    }

    fun setLockTimerStatus(enabled: Boolean) {
        isLockTimerEnabled = enabled
    }


    private val _selectedAnimation = mutableStateOf(
        MyPreferenceManager.getString(
            getApplication(),
            getApplication<Application>().getString(R.string.selected_animation), "Circling"
        )
    )
    val selectedAnimation: String
        get() = _selectedAnimation.value

    private val _selectedColorTheme = mutableStateOf(
        MyPreferenceManager.getString(
            getApplication(),
            getApplication<Application>().getString(R.string.selected_color_theme),
            getApplication<Application>().getString(R.string.color_theme_AW)
        )
    )
    val selectedColorTheme: String
        get() = _selectedColorTheme.value

    val colorThemes = listOf(
        getApplication<Application>().getString(R.string.color_theme_AW),
        getApplication<Application>().getString(R.string.color_theme_WR),
        getApplication<Application>().getString(R.string.color_theme_TW),
        getApplication<Application>().getString(R.string.color_theme_TR),
    )

    private var _animationOptions by mutableStateOf(
        listOf(
            OptionItem("Circling", "Test", circlingNumberInput, "phases"),
            OptionItem("Blinking", "Test", blinkingNumberInput, "times"),
//        OptionItem("R-Blinking", "Test", reverseBlinkingNumberInput,"times"),
        )
    )
    val animationOptions: List<OptionItem> get() = _animationOptions

    fun updateIconInput(input: String) {
        iconNumber = input.filter { input.isDigitsOnly() }
    }

    fun updateMinuteInput(input: String) {
        messageAtMinute = input.filter { input.isDigitsOnly() }
        MyPreferenceManager.setInt(
            getApplication(),
            getApplication<Application>().getString(R.string.minute_of_message),
            messageAtMinute.toIntOrNull() ?: 0
        )
    }

    fun saveUpdateIntervalInput() {
        val seconds = updateIntervalInput.toIntOrNull() ?: 0
        MyPreferenceManager.setInt(
            getApplication(),
            getApplication<Application>().getString(R.string.update_interval),
            seconds
        )
        Toast.makeText(
            getApplication(),
            "Icon updates every $seconds seconds!",
            Toast.LENGTH_SHORT
        ).show()
    }

    fun saveColorAtMinute() {
        val minutes = colorAtMinute.toIntOrNull() ?: 0
        MyPreferenceManager.setInt(
            getApplication(),
            getApplication<Application>().getString(R.string.minute_of_color_change),
            minutes
        )
        Toast.makeText(
            getApplication(),
            "Color matures at $minutes minutes!",
            Toast.LENGTH_SHORT
        ).show()
    }

    fun showNotification() {
        val number = iconNumber.toIntOrNull() ?: 0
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
        val number = iconNumber.toIntOrNull() ?: 0
        notificationHelper.showCirclingAnimation(number, phases)
    }

    private fun showBlinkingAnimation(times: Int) {
        val number = iconNumber.toIntOrNull() ?: 0
        notificationHelper.showBlinkingAnimation(number, times)
    }

    fun clearNotification() {
        notificationHelper.clearNotification()
        getApplication<Application>().stopService(
            Intent(
                getApplication(),
                TimerService::class.java
            )
        )
        getApplication<Application>().stopService(
            Intent(
                getApplication(),
                LockTimerService::class.java
            )
        )
    }

    fun showToastMessage() {
        showMessage(getApplication(), messageAtMinute.toIntOrNull() ?: 0)
    }

    fun setSelectedAnimation(animation: String = "Circling") {
        _selectedAnimation.value = animation
        MyPreferenceManager.setString(
            getApplication(),
            getApplication<Application>().getString(R.string.selected_animation), animation
        )
    }

    fun setSelectedColorTheme(colorTheme: String) {
        _selectedColorTheme.value = colorTheme
        MyPreferenceManager.setString(
            getApplication(),
            getApplication<Application>().getString(R.string.selected_color_theme), colorTheme
        )
    }

    fun updateTextFieldValue(desc: String, newValue: String) {
        val filteredValue = newValue.filter { it.isDigit() }
        _animationOptions = _animationOptions.map { option ->
            if (option.desc == desc) option.copy(textFieldValue = filteredValue) else option
        }
        when (desc) {
            "Circling" -> MyPreferenceManager.setInt(
                getApplication(),
                getApplication<Application>().getString(R.string.circling_phases),
                filteredValue.toIntOrNull() ?: 0
            )

            "Blinking" -> MyPreferenceManager.setInt(
                getApplication(),
                getApplication<Application>().getString(R.string.blinking_times),
                filteredValue.toIntOrNull() ?: 0
            )
//            "R-Blinking" -> MyPreferenceManager.setInt(getApplication(), "reverse_blinking_times", filteredValue.toIntOrNull() ?: 0)
        }
    }

}