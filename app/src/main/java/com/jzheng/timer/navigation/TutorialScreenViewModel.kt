package com.jzheng.timer.navigation

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.jzheng.timer.NotificationHelper
import com.jzheng.timer.R
import com.jzheng.timer.tools.MyPreferenceManager

class TutorialScreenViewModel(application: Application) : AndroidViewModel(application){
    private val context = getApplication<Application>()
    private val notificationHelper = NotificationHelper(getApplication())

    var thresholdInMinute by mutableStateOf(
        MyPreferenceManager.getInt(
            context,
            context.getString(R.string.threshold_in_minute),
            12
        ).toString()
    )

    fun saveThresholdInMinute() {
        val minutes = thresholdInMinute.toIntOrNull() ?: 0
        MyPreferenceManager.setInt(
            context,
            context.getString(R.string.threshold_in_minute),
            minutes
        )
    }

}

class TutorialScreenViewModelFactory(private val application: Application) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TutorialScreenViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return TutorialScreenViewModel(application) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}