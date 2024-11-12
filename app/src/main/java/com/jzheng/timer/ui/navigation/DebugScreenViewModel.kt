package com.jzheng.timer.ui.navigation

import android.app.Application
import android.content.Intent
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.text.isDigitsOnly
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.jzheng.timer.R
import com.jzheng.timer.service.TimerService
import com.jzheng.timer.tools.MyPermissionManager
import com.jzheng.timer.tools.MyPreferenceManager
import com.jzheng.timer.tools.NotificationHelper
import com.jzheng.timer.tools.showMessage
import com.jzheng.timer.ui.OptionItem

class DebugScreenViewModel(application: Application) : AndroidViewModel(application) {
    private val context = getApplication<Application>()
    private val notificationHelper = NotificationHelper(getApplication())

    var iconNumber by mutableStateOf("0")
        private set

    var messageAtMinute by mutableStateOf(
        MyPreferenceManager.getInt(
            context,
            context.getString(R.string.minute_of_message),
            30
        ).toString()
    )

    var colorAtMinute by mutableStateOf(
        MyPreferenceManager.getInt(
            context,
            context.getString(R.string.minute_of_color_change),
            30
        ).toString()
    )

    var updateInterval by mutableStateOf(
        MyPreferenceManager.getInt(
            context,
            context.getString(R.string.update_interval),
            60
        ).toString()
    )

    var animationInterval by mutableStateOf(
        MyPreferenceManager.getInt(
            context,
            context.getString(R.string.animation_interval),
            1
        ).toString()
    )

    var iconCornerRadius by mutableStateOf(
        MyPreferenceManager.getInt(
            context,
            context.getString(R.string.icon_corner_radius),
            60
        ).toString()
    )

    private var circlingNumberInput by mutableStateOf("8")
    private var blinkingNumberInput by mutableStateOf("3")

    private var _isMessageEnabled = mutableStateOf(
        MyPreferenceManager.getBoolean(
            context,
            context.getString(R.string.is_message_enabled)
        )
    )

    var isMessageEnabled: Boolean
        get() = _isMessageEnabled.value
        set(value) {
            _isMessageEnabled.value = value
            MyPreferenceManager.setBoolean(
                context,
                context.getString(R.string.is_message_enabled),
                value
            )
        }

    private var _isAnimationEnabled = mutableStateOf(
        MyPreferenceManager.getBoolean(
            context,
            context.getString(R.string.is_animation_enabled)
        )
    )
    var isAnimationEnabled: Boolean
        get() = _isAnimationEnabled.value
        set(value) {
            _isAnimationEnabled.value = value
            MyPreferenceManager.setBoolean(
                context,
                context.getString(R.string.is_animation_enabled),
                value
            )
        }

    private var _isTimerEnabled = mutableStateOf(
        MyPreferenceManager.getBoolean(
            context,
            context.getString(R.string.is_timer_enabled)
        )
    )

    var isTimerEnabled: Boolean
        get() = _isTimerEnabled.value
        set(value) {
            _isTimerEnabled.value = value
            MyPreferenceManager.setBoolean(
                context,
                context.getString(R.string.is_timer_enabled),
                value
            )
        }

    private var _isLockTimerEnabled = mutableStateOf(
        MyPreferenceManager.getBoolean(
            context,
            context.getString(R.string.is_lock_timer_enabled)
        )
    )

    var isLockTimerEnabled: Boolean
        get() = _isLockTimerEnabled.value
        set(value) {
            _isLockTimerEnabled.value = value
            MyPreferenceManager.setBoolean(
                context,
                context.getString(R.string.is_lock_timer_enabled),
                value
            )
        }

    private val _selectedAnimation = mutableStateOf(
        MyPreferenceManager.getString(
            context,
            context.getString(R.string.selected_animation),
            "Circling"
        )
    )
    val selectedAnimation: String
        get() = _selectedAnimation.value

    private val _selectedColorTheme = mutableStateOf(
        MyPreferenceManager.getString(
            context,
            context.getString(R.string.selected_color_theme),
            context.getString(R.string.color_theme_AW)
        )
    )
    val selectedColorTheme: String
        get() = _selectedColorTheme.value

    val colorThemes = listOf(
        context.getString(R.string.color_theme_AW),
        context.getString(R.string.color_theme_WR),
        context.getString(R.string.color_theme_TW),
        context.getString(R.string.color_theme_TR),
    )

    private var _animationOptions by mutableStateOf(
        listOf(
            OptionItem("Circling", "Test", circlingNumberInput, "phases"),
            OptionItem("Blinking", "Test", blinkingNumberInput, "times"),
        )
    )
    val animationOptions: List<OptionItem> get() = _animationOptions

    fun updateIconInput(input: String) {
        iconNumber = input.filter { input.isDigitsOnly() }
    }

    fun saveUpdateInterval() {
        val seconds = updateInterval.toIntOrNull() ?: 0
        MyPreferenceManager.setInt(
            context,
            context.getString(R.string.update_interval),
            seconds
        )
        showToast("Icon updates every $seconds seconds.")
    }

    fun saveAnimationInterval() {
        val seconds = animationInterval.toIntOrNull() ?: 0
        MyPreferenceManager.setInt(
            context,
            context.getString(R.string.animation_interval),
            seconds
        )
        showToast("Animation updates every $seconds intervals.")
    }

    fun saveColorAtMinute() {
        val minutes = colorAtMinute.toIntOrNull() ?: 0
        MyPreferenceManager.setInt(
            context,
            context.getString(R.string.minute_of_color_change),
            minutes
        )
        showToast("Color matures at $minutes minutes!")
    }

    fun saveIconCornerRadius() {
        val radius = iconCornerRadius.toIntOrNull() ?: 0
        MyPreferenceManager.setInt(
            context,
            context.getString(R.string.icon_corner_radius),
            radius
        )
        showNotification()
        showToast("Icon corner radius is set to $radius%.")
    }

    fun showToastMessage() {
        val minute = messageAtMinute.toIntOrNull() ?: 0
        MyPreferenceManager.setInt(
            context,
            context.getString(R.string.minute_of_message),
            minute
        )
        showMessage(context, messageAtMinute.toIntOrNull() ?: 0)
    }

    fun showNotification() {
        if (MyPermissionManager.checkNotificationPermission(context)) {
            val number = iconNumber.toIntOrNull() ?: 0
            notificationHelper.showNotification(number, true)
        } else {
            MyPermissionManager.requestNotificationPermission(context)
        }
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
        val number = iconNumber.toIntOrNull() ?: 0
        notificationHelper.showCirclingAnimation(number, phases)
    }

    private fun showBlinkingAnimation(times: Int) {
        val number = iconNumber.toIntOrNull() ?: 0
        notificationHelper.showBlinkingAnimation(number, times)
    }

    fun clearNotification() {
        notificationHelper.clearNotification()
        context.stopService(
            Intent(
                context,
                TimerService::class.java
            )
        )
    }

    fun setSelectedAnimation(animation: String = "Circling") {
        _selectedAnimation.value = animation
        MyPreferenceManager.setString(
            context,
            context.getString(R.string.selected_animation),
            animation
        )
    }

    fun setSelectedColorTheme(colorTheme: String) {
        _selectedColorTheme.value = colorTheme
        MyPreferenceManager.setString(
            context,
            context.getString(R.string.selected_color_theme),
            colorTheme
        )
    }

    fun updateTextFieldValue(desc: String, newValue: String) {
        val filteredValue = newValue.filter { it.isDigit() }
        _animationOptions = _animationOptions.map { option ->
            if (option.desc == desc) option.copy(textFieldValue = filteredValue) else option
        }
        when (desc) {
            "Circling" -> MyPreferenceManager.setInt(
                context,
                context.getString(R.string.circling_phases),
                filteredValue.toIntOrNull() ?: 0
            )

            "Blinking" -> MyPreferenceManager.setInt(
                context,
                context.getString(R.string.blinking_times),
                filteredValue.toIntOrNull() ?: 0
            )
        }
    }

    private fun showToast(message: String) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }

}

class DebugScreenViewModelFactory(private val application: Application) :
    ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DebugScreenViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return DebugScreenViewModel(application) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}