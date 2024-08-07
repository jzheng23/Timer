package com.example.indicator

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val context: Context
        get() = getApplication<MyApp>().applicationContext
    private val notificationHelper = NotificationHelper(context)

    var numberInput by mutableStateOf("")
        private set

    fun updateNumberInput(input: String) {
        numberInput = input
    }

    fun showNotification() {
        val number = numberInput.toIntOrNull() ?: 0
        notificationHelper.showNotification(number)
    }

    fun clearNotification() {
        notificationHelper.clearNotification()
    }

}