package com.jzheng.timer.navigation

import android.app.Application
import android.content.Context
import android.media.AudioManager
import android.media.RingtoneManager
import android.os.Build
import android.os.CombinedVibration
import android.os.VibrationEffect
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.jzheng.timer.NotificationHelper
import com.jzheng.timer.R
import com.jzheng.timer.data.TutorialPage
import com.jzheng.timer.tools.MyPreferenceManager
import com.jzheng.timer.ui.ButtonCard
import com.jzheng.timer.ui.InputCard
import com.jzheng.timer.ui.RadioButtonGroup
import com.jzheng.timer.ui.SwitchCard
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class SharedViewModel(application: Application) : AndroidViewModel(application) {
    private val context = getApplication<Application>()
    private val notificationHelper = NotificationHelper(getApplication())

    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    val options = listOf(
        "Only once at the threshold",
        "Every minute after the threshold",
        "Never/disabled"
    )

    private val _currentPageIndex = mutableIntStateOf(0)
    val currentPageIndex: State<Int> get() = _currentPageIndex
    fun setPageIndex(index: Int) {
        _currentPageIndex.intValue = index
    }

    private var _isColorTested = MutableStateFlow(false)
    private val isColorTested: StateFlow<Boolean> = _isColorTested
    private var isAnimationTested by mutableStateOf(false)
    private var isMessageTested by mutableStateOf(false)
    private var isSoundTested by mutableStateOf(false)
    private var isVibrationTested by mutableStateOf(false)

    var isColorEnabled by mutableStateOf(true)
    var isYellowEnabled by mutableStateOf(false)
    var messageFrequency by mutableStateOf(options[0])
    var animationFrequency by mutableStateOf(options[0])
    var soundFrequency by mutableStateOf(options[0])
    var vibrationFrequency by mutableStateOf(options[0])

    var thresholdInMinute by mutableStateOf(
        MyPreferenceManager.getInt(
            context,
            context.getString(R.string.threshold_in_minute),
            5
        ).toString()
    )

    private val _selectedAnimation = mutableStateOf(
        MyPreferenceManager.getString(
            context,
            context.getString(R.string.selected_animation),
            "Blinking"
        )
    )
    val selectedAnimation: String
        get() = _selectedAnimation.value

    private fun testColor() {
        MyPreferenceManager.setString(
            context,
            context.getString(R.string.selected_color_theme),
            context.getString(R.string.color_theme_WR),
        )
        notificationHelper.showNotification(99, true)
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

            else -> {
            }
        }
        notificationHelper.showNotification(99, true)
    }

    private fun testAnimation() {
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
        _selectedAnimation.value = animation
        MyPreferenceManager.setString(
            context,
            context.getString(R.string.selected_animation),
            animation
        )
    }

    private fun testMessage() {
        Toast.makeText(
            context,
            "Hey, you have been using your phone for $thresholdInMinute minutes!",
            Toast.LENGTH_SHORT
        )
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

    fun checkRingerMode(): Int {
        return audioManager.ringerMode
    }

    private fun testSound() {
        val notificationSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        val ringtone = RingtoneManager.getRingtone(context, notificationSound)
        ringtone.play()
    }

    private fun testVibration() {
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
        val minutes = thresholdInMinute.toIntOrNull() ?: 0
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

    val tutorialPages = listOf(
        TutorialPage(
            title = "More noticeable features",
            description = context.getString(R.string.intro_features),
            isNextEnabled = true
        ) {},
        TutorialPage(
            title = "Threshold of session length",
            description = context.getString(R.string.threshold),
            isNextEnabled = true
        ) {
            TableContent()
            Text(
                text = context.getString(R.string.table_desc),
                style = MaterialTheme.typography.bodyLarge,
            )
            Spacer(modifier = Modifier.height(10.dp))
            InputCard(
                desc = "Set your threshold",
                value = thresholdInMinute,
                label = "The threshold",
                onValueChange = {
                    thresholdInMinute = it
                    saveThresholdInMinute()
                },
            )
            Spacer(modifier = Modifier.height(10.dp))
        },
        TutorialPage(
            title = "Color change",
            description = context.getString(R.string.color_change),
            isNextEnabled = isColorTested.value
        ) {
            ButtonCard(
                desc = "Change the icon color",
                onAuthClick = {
                    testColor()
                    _isColorTested.value = true
                },
                buttonText = "Test"
            )
            SwitchCard(
                desc = "Enable/disable the color change",
                isChecked = isColorEnabled,
                onCheckedChange = {
                    if (it) {
                        saveColorTheme(1)
                    } else {
                        saveColorTheme(0)
                    }
                    isColorEnabled = it
                }
            )
            SwitchCard(
                desc = "Use yellow instead of red (for color-blind)",
                isChecked = isYellowEnabled,
                onCheckedChange = {
                    if (it) {
                        saveColorTheme(2)
                    } else {
                        saveColorTheme(1)
                    }
                    isYellowEnabled = it
                },
                isEnabled = isColorEnabled
            )
        },
        TutorialPage(
            title = "Toast message",
            description = context.getString(R.string.toast_message_test),
            isNextEnabled = isMessageTested
        ) {
            ButtonCard(
                desc = "Show a toast message",
                onAuthClick = {
                    testMessage()
                    isMessageTested = true
                },
                buttonText = "Test"
            )
            RadioButtonGroup(
                desc = "When to show the toast message?",
                options = options,
                selectedOption = messageFrequency,
                onOptionSelected = {
                    saveMessageFrequency(it)
                }
            )
        },
        TutorialPage(
            title = "Animation",
            description = context.getString(R.string.animation),
            isNextEnabled = isAnimationTested
        ) {
            ButtonCard(
                desc = "Play an animation",
                onAuthClick = {
                    testAnimation()
                    isAnimationTested = true
                },
                buttonText = "Test"
            )
            RadioButtonGroup(
                desc = "When to show the animation?",
                options = options,
                selectedOption = animationFrequency,
                onOptionSelected = {
                    saveAnimationFrequency(it)
                }
            )
            RadioButtonGroup(
                desc = "Which animation to show?",
                options = listOf("Blinking", "Circling"),
                selectedOption = selectedAnimation,
                isEnabled = (animationFrequency != "Never/disabled"),
                onOptionSelected = {
                    saveSelectedAnimation(it)
                }
            )
        },
        TutorialPage(
            title = "Sound",
            description = context.getString(R.string.play_sound),
            isNextEnabled = isSoundTested
        ) {
            var showDialog by remember { mutableStateOf(false) }
            ButtonCard(
                desc = "Play a sound",
                onAuthClick = {
                    if (checkRingerMode() == 2) {
                        testSound()
                        isSoundTested = true
                    } else {
                        showDialog = true
                    }
                },
                buttonText = "Test"
            )
            if (showDialog) {
                AlertDialog(
                    onDismissRequest = { showDialog = false },
                    title = {
                        Text("Phone is muted")
                    },
                    text = {
                        Text(context.getString(R.string.sound_permission))
                    },
                    confirmButton = {
                        Button(
                            onClick = { showDialog = false }
                        ) {
                            Text("Confirm")
                        }
                    },
                    dismissButton = {
                        Button(
                            onClick = {
                                isSoundTested = true
                                saveSoundFrequency(options[2])

                                showDialog = false
                            }
                        ) {
                            Text("Skip")
                        }
                    }
                )
            }
            RadioButtonGroup(
                desc = "When to play the sound?",
                options = options,
                selectedOption = if (checkRingerMode() == 2) {
                    soundFrequency
                } else options[2],
                isEnabled = (checkRingerMode() == 2),
                onOptionSelected = {
                    saveSoundFrequency(it)
                }
            )
        },
        TutorialPage(
            title = "Vibration",
            description = context.getString(R.string.play_vib),
            isNextEnabled = isVibrationTested
        ) {
            var showDialog by remember { mutableStateOf(false) }
            ButtonCard(
                desc = "Play a vibration",
                onAuthClick = {
                    if (checkRingerMode() != 0) {
                        testVibration()
                        isVibrationTested = true
                    } else {
                        showDialog = true
                    }
                },
                buttonText = "Test"
            )
            if (showDialog) {
                AlertDialog(
                    onDismissRequest = { showDialog = false },
                    title = {
                        Text("Vibration is disabled")
                    },
                    text = {
                        Text(context.getString(R.string.vibration_permission))
                    },
                    confirmButton = {
                        Button(
                            onClick = { showDialog = false }
                        ) {
                            Text("Confirm")
                        }
                    },
                    dismissButton = {
                        Button(
                            onClick = {
                                isVibrationTested = true
                                saveVibrationFrequency(options[2])
                                showDialog = false
                            }
                        ) {
                            Text("Skip")
                        }
                    }
                )
            }
            RadioButtonGroup(
                desc = "When to play the vibration?",
                options = options,
                selectedOption = if (checkRingerMode() != 0) {
                    vibrationFrequency
                } else options[2],
                isEnabled = (checkRingerMode() != 0),
                onOptionSelected = {
                    saveVibrationFrequency(it)
                }
            )
//            ToReviewPage()
        },
    )
}

class TutorialScreenViewModelFactory(private val application: Application) :
    ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SharedViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return SharedViewModel(application) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}